# Endpoint autentikasi: registrasi, login, profil, ganti password, serta lupa dan reset
# password. Endpoint sensitif dibatasi laju permintaannya, dan setiap perubahan password
# mencabut seluruh token akses maupun sesi perangkat yang lama.

from fastapi import APIRouter, Depends, HTTPException, Request, status
from sqlalchemy.orm import Session as DBSession

from app.api.deps import get_current_user
from app.core.config import settings
from app.core.database import get_db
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
    ForgotPasswordRequest,
    LoginRequest,
    RegisterRequest,
    ResetPasswordRequest,
    UpdateProfileRequest,
    UserOut,
)
from app.services.notification_service import deliver_password_reset
from app.utils.response import success_response

router = APIRouter()

INVALID_CREDENTIALS = "Email/username atau password salah."
INVALID_RESET_TOKEN = "Token reset tidak valid, sudah dipakai, atau sudah kedaluwarsa."


def _build_auth_data(db: DBSession, user: User, device_info: str | None) -> AuthData:
    device_session = crud_session.create_session(
        db,
        user_id=user.id,
        device_info=device_info
    )
    db.commit()
    db.refresh(user)

    return AuthData(
        access_token=create_access_token(user.id, user.password_changed_at),
        expires_in=settings.ACCESS_TOKEN_EXPIRE_MINUTES * 60,
        session_id=str(device_session.session_id),
        user=UserOut.model_validate(user)
    )


@router.post("/auth/register", status_code=status.HTTP_201_CREATED)
@limiter.limit(settings.RATE_LIMIT_REGISTER)
def register(request: Request, payload: RegisterRequest, db: DBSession = Depends(get_db)):
    if crud_user.get_by_email(db, payload.email):
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="Email sudah terdaftar."
        )

    if crud_user.get_by_username(db, payload.username):
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="Username sudah dipakai."
        )

    user = crud_user.create_user(
        db,
        email=payload.email,
        username=payload.username,
        password=payload.password,
        full_name=payload.full_name
    )

    auth_data = _build_auth_data(db, user, payload.device_info)
    return success_response("Registrasi berhasil", auth_data.model_dump(mode="json"), code=201)


@router.post("/auth/login")
@limiter.limit(settings.RATE_LIMIT_LOGIN)
def login(request: Request, payload: LoginRequest, db: DBSession = Depends(get_db)):
    user = crud_user.get_by_identifier(db, payload.identifier)

    if user is None:
        waste_password_cycle(payload.password)
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=INVALID_CREDENTIALS
        )

    if not verify_password(payload.password, user.hashed_password):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=INVALID_CREDENTIALS
        )

    if not user.is_active:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Akun sedang tidak aktif."
        )

    auth_data = _build_auth_data(db, user, payload.device_info)
    return success_response("Login berhasil", auth_data.model_dump(mode="json"))


@router.get("/auth/me")
def read_profile(current_user: User = Depends(get_current_user)):
    data = UserOut.model_validate(current_user)
    return success_response("Profil pengguna", data.model_dump(mode="json"))


@router.put("/auth/profile")
def update_profile(
    payload: UpdateProfileRequest,
    db: DBSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    if payload.username and payload.username != current_user.username:
        if crud_user.get_by_username(db, payload.username):
            raise HTTPException(
                status_code=status.HTTP_409_CONFLICT,
                detail="Username sudah dipakai."
            )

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


@router.post("/auth/change-password")
def change_password(
    payload: ChangePasswordRequest,
    db: DBSession = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    if not verify_password(payload.current_password, current_user.hashed_password):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Password lama tidak cocok."
        )

    if payload.current_password == payload.new_password:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Password baru harus berbeda dari password lama."
        )

    crud_user.update_password(db, current_user, payload.new_password)
    crud_session.revoke_user_sessions(db, current_user.id)
    crud_password_reset.invalidate_for_user(db, current_user.id)

    auth_data = _build_auth_data(db, current_user, payload.device_info)
    return success_response(
        "Password berhasil diubah. Perangkat lain otomatis keluar.",
        auth_data.model_dump(mode="json")
    )


@router.post("/auth/forgot-password")
@limiter.limit(settings.RATE_LIMIT_FORGOT_PASSWORD)
def forgot_password(
    request: Request,
    payload: ForgotPasswordRequest,
    db: DBSession = Depends(get_db)
):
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


@router.post("/auth/reset-password")
@limiter.limit(settings.RATE_LIMIT_RESET_PASSWORD)
def reset_password(
    request: Request,
    payload: ResetPasswordRequest,
    db: DBSession = Depends(get_db)
):
    reset_token = crud_password_reset.get_valid_token(db, payload.token)

    if reset_token is None:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=INVALID_RESET_TOKEN
        )

    user = crud_user.get_by_id(db, reset_token.user_id)
    if user is None:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=INVALID_RESET_TOKEN
        )

    crud_user.update_password(db, user, payload.new_password)
    crud_password_reset.mark_used(db, reset_token)
    crud_session.revoke_user_sessions(db, user.id)
    db.commit()

    return success_response("Password berhasil direset, silakan login kembali.")
