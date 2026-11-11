# Endpoint autentikasi: registrasi, login, logout, profil, ganti password, serta lupa dan
# reset password. Endpoint sensitif dibatasi laju permintaannya, dan setiap perubahan
# password mencabut seluruh token akses maupun sesi perangkat yang lama.
#
# [FE] Setelah register/login, simpan access_token dan session_id (misal di DataStore).
#      Kirim token di header "Authorization: Bearer <token>" untuk endpoint yang butuh login.
#      Kalau dapat error_code TOKEN_INVALID dari endpoint mana pun, hapus token lalu
#      arahkan ke layar login.

from fastapi import APIRouter, Depends, Request, status
from sqlalchemy.orm import Session as DBSession

from app.api.deps import AuthContext, get_current_auth, get_current_user
from app.core.config import settings
from app.core.database import get_db
from app.core.errors import AppError
from app.core.limiter import limiter
from app.core.security import (
    create_access_token,
    generate_reset_token,
    verify_password,
    waste_password_cycle,
)
from app.crud import crud_password_reset, crud_session, crud_user
from app.models.user import User
from app.schemas.user import (
    AuthData,
    ChangePasswordRequest,
    ForgotPasswordData,
    ForgotPasswordRequest,
    LoginRequest,
    LogoutRequest,
    RegisterRequest,
    ResetPasswordRequest,
    UpdateProfileRequest,
    UserOut,
)
from app.schemas.common import ApiResponse, error_responses
from app.services.notification_service import deliver_password_reset
from app.utils.response import success_response

router = APIRouter()


def _build_auth_data(db: DBSession, user: User, device_info: str | None) -> AuthData:
    device_session = crud_session.create_session(
        db,
        user_id=user.id,
        device_info=device_info
    )
    db.commit()
    db.refresh(user)

    return AuthData(
        access_token=create_access_token(
            user.id, str(device_session.session_id), user.password_changed_at
        ),
        expires_in=settings.ACCESS_TOKEN_EXPIRE_MINUTES * 60,
        session_id=str(device_session.session_id),
        user=UserOut.model_validate(user)
    )


@router.post(
    "/auth/register",
    status_code=status.HTTP_201_CREATED,
    response_model=ApiResponse[AuthData],
    summary="Daftar akun baru (langsung login)",
    responses=error_responses("EMAIL_TAKEN", "USERNAME_TAKEN", "RATE_LIMITED"),
)
@limiter.limit(settings.RATE_LIMIT_REGISTER)
def register(request: Request, payload: RegisterRequest, db: DBSession = Depends(get_db)):
    if crud_user.get_by_email(db, payload.email):
        raise AppError("EMAIL_TAKEN")

    if crud_user.get_by_username(db, payload.username):
        raise AppError("USERNAME_TAKEN")

    user = crud_user.create_user(
        db,
        email=payload.email,
        username=payload.username,
        password=payload.password,
        full_name=payload.full_name
    )

    auth_data = _build_auth_data(db, user, payload.device_info)
    return success_response("Registrasi berhasil", auth_data.model_dump(mode="json"), code=201)


@router.post(
    "/auth/login",
    response_model=ApiResponse[AuthData],
    summary="Login dengan email atau username",
    responses=error_responses("INVALID_CREDENTIALS", "ACCOUNT_INACTIVE", "RATE_LIMITED"),
)
@limiter.limit(settings.RATE_LIMIT_LOGIN)
def login(request: Request, payload: LoginRequest, db: DBSession = Depends(get_db)):
    user = crud_user.get_by_identifier(db, payload.identifier)

    if user is None:
        waste_password_cycle(payload.password)
        raise AppError("INVALID_CREDENTIALS")

    if not verify_password(payload.password, user.hashed_password):
        raise AppError("INVALID_CREDENTIALS")

    if not user.is_active:
        raise AppError("ACCOUNT_INACTIVE")

    auth_data = _build_auth_data(db, user, payload.device_info)
    return success_response("Login berhasil", auth_data.model_dump(mode="json"))


@router.post(
    "/auth/logout",
    response_model=ApiResponse[None],
    summary="Keluar dari akun",
    responses=error_responses("AUTH_REQUIRED", "TOKEN_INVALID", "ACCOUNT_INACTIVE"),
)
def logout(
    payload: LogoutRequest | None = None,
    db: DBSession = Depends(get_db),
    auth: AuthContext = Depends(get_current_auth)
):
    # [FE] Panggil saat tombol "Keluar dari Akun" ditekan, lalu hapus token & session_id
    #      yang tersimpan di HP apa pun hasilnya (sukses maupun error), supaya user tidak
    #      tertahan di aplikasi kalau server sedang mati.
    if payload is not None and payload.all_devices:
        crud_session.revoke_user_sessions(db, auth.user.id)
        message = "Berhasil keluar dari semua perangkat."
    else:
        crud_session.revoke_session(db, auth.session)
        message = "Berhasil keluar."
    db.commit()

    return success_response(message)


@router.get(
    "/auth/me",
    response_model=ApiResponse[UserOut],
    summary="Ambil profil user yang sedang login",
    responses=error_responses("AUTH_REQUIRED", "TOKEN_INVALID", "ACCOUNT_INACTIVE"),
)
def read_profile(current_user: User = Depends(get_current_user)):
    data = UserOut.model_validate(current_user)
    return success_response("Profil pengguna", data.model_dump(mode="json"))


@router.put(
    "/auth/profile",
    response_model=ApiResponse[UserOut],
    summary="Ubah nama lengkap dan/atau username",
    responses=error_responses("USERNAME_TAKEN", "AUTH_REQUIRED", "TOKEN_INVALID", "ACCOUNT_INACTIVE"),
)
def update_profile(
    payload: UpdateProfileRequest,
    db: DBSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    if payload.username and payload.username != current_user.username:
        existing = crud_user.get_by_username(db, payload.username)
        # Mengganti huruf besar/kecil username sendiri ("budi" -> "Budi") tetap boleh.
        if existing is not None and existing.id != current_user.id:
            raise AppError("USERNAME_TAKEN")

    user = crud_user.update_profile(
        db,
        current_user,
        full_name=payload.full_name,
        username=payload.username
    )
    db.commit()
    db.refresh(user)

    data = UserOut.model_validate(user)
    return success_response("Profil berhasil diperbarui", data.model_dump(mode="json"))


@router.post(
    "/auth/change-password",
    response_model=ApiResponse[AuthData],
    summary="Ganti password (perangkat lain otomatis keluar)",
    responses=error_responses(
        "WRONG_CURRENT_PASSWORD", "PASSWORD_UNCHANGED",
        "AUTH_REQUIRED", "TOKEN_INVALID", "ACCOUNT_INACTIVE",
    ),
)
def change_password(
    payload: ChangePasswordRequest,
    db: DBSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    # [FE] Respons berisi access_token dan session_id BARU. Wajib ganti token yang
    #      tersimpan, karena token lama langsung tidak berlaku.
    if not verify_password(payload.current_password, current_user.hashed_password):
        raise AppError("WRONG_CURRENT_PASSWORD")

    if payload.current_password == payload.new_password:
        raise AppError("PASSWORD_UNCHANGED")

    crud_user.update_password(db, current_user, payload.new_password)
    crud_session.revoke_user_sessions(db, current_user.id)
    crud_password_reset.invalidate_for_user(db, current_user.id)

    auth_data = _build_auth_data(db, current_user, payload.device_info)
    return success_response(
        "Password berhasil diubah. Perangkat lain otomatis keluar.",
        auth_data.model_dump(mode="json")
    )


@router.post(
    "/auth/forgot-password",
    response_model=ApiResponse[ForgotPasswordData],
    summary="Minta token reset password",
    responses=error_responses("RATE_LIMITED"),
)
@limiter.limit(settings.RATE_LIMIT_FORGOT_PASSWORD)
def forgot_password(
    request: Request,
    payload: ForgotPasswordRequest,
    db: DBSession = Depends(get_db)
):
    if settings.PUBLIC_SERVER_MODE:
        # Email delivery is not implemented yet; do not claim mail was sent or log tokens.
        raise AppError("PASSWORD_RESET_UNAVAILABLE")
    # [FE] Respons selalu sukses walau email tidak terdaftar (supaya orang lain tidak bisa
    #      mengecek email siapa saja yang terdaftar). Tampilkan layar "cek email kamu".
    # [NEXT] notification_service belum benar-benar mengirim email; token baru dicetak di
    #        log server. Perlu SMTP / layanan email sebelum rilis.
    user = crud_user.get_by_email(db, payload.email)
    data = {"email": payload.email}

    if user is not None:
        raw_token = generate_reset_token()
        crud_password_reset.create_token(db, user.id, raw_token)
        db.commit()

        deliver_password_reset(user.email, raw_token, settings.RESET_TOKEN_EXPIRE_MINUTES)

        if settings.RESET_TOKEN_IN_RESPONSE:
            data["reset_token"] = raw_token
            data["expires_in"] = settings.RESET_TOKEN_EXPIRE_MINUTES * 60

    return success_response(
        "Jika email terdaftar, instruksi reset password telah dikirim.",
        data
    )


@router.post(
    "/auth/reset-password",
    response_model=ApiResponse[None],
    summary="Reset password memakai token dari email",
    responses=error_responses("INVALID_RESET_TOKEN", "RATE_LIMITED"),
)
@limiter.limit(settings.RATE_LIMIT_RESET_PASSWORD)
def reset_password(
    request: Request,
    payload: ResetPasswordRequest,
    db: DBSession = Depends(get_db)
):
    reset_token = crud_password_reset.get_valid_token(db, payload.token)

    if reset_token is None:
        raise AppError("INVALID_RESET_TOKEN")

    user = crud_user.get_by_id(db, reset_token.user_id)
    if user is None:
        raise AppError("INVALID_RESET_TOKEN")

    crud_user.update_password(db, user, payload.new_password)
    crud_password_reset.mark_used(db, reset_token)
    crud_session.revoke_user_sessions(db, user.id)
    db.commit()

    return success_response("Password berhasil direset, silakan login kembali.")
