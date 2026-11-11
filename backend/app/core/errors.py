# Katalog kode error dan penanganan error terpusat. Setiap kegagalan, dari validasi input
# sampai database mati, dikirim ke klien dalam satu bentuk yang sama:
#
#   {
#     "status": "error",
#     "code": 401,                         <- sama dengan HTTP status code
#     "error_code": "INVALID_CREDENTIALS", <- kunci tetap, dipakai FE untuk percabangan logika
#     "message": "Email/username atau password salah.",  <- boleh langsung ditampilkan ke user
#     "errors": null,                      <- daftar {field, message} khusus VALIDATION_ERROR
#     "meta": {"timestamp": "...", "request_id": "ab12cd34"}
#   }
#
# [FE] Jangan bandingkan isi "message" di kode Android karena kalimatnya bisa berubah.
#      Pakai "error_code" untuk logika (misal TOKEN_INVALID -> arahkan ke layar login),
#      dan tampilkan "message" apa adanya ke user. Untuk VALIDATION_ERROR, tampilkan
#      errors[].message di bawah field yang sesuai (errors[].field = nama field request).
# [FE] Kalau user lapor bug, minta "request_id" dari meta; backend bisa cari di log.
# [NEXT] Kode error baru cukup ditambahkan ke ERROR_CATALOG; dokumentasi Swagger ikut
#        terbarui otomatis.

from typing import Any, Optional

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from loguru import logger
from slowapi.errors import RateLimitExceeded
from sqlalchemy.exc import OperationalError
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.utils.response import error_response

# kode -> (HTTP status, pesan bawaan untuk user)
ERROR_CATALOG: dict[str, tuple[int, str]] = {
    # Umum
    "VALIDATION_ERROR": (422, "Data yang dikirim tidak valid."),
    "BAD_REQUEST": (400, "Permintaan tidak valid."),
    "NOT_FOUND": (404, "Endpoint tidak ditemukan."),
    "METHOD_NOT_ALLOWED": (405, "Metode HTTP tidak didukung untuk endpoint ini."),
    "RATE_LIMITED": (429, "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."),
    "INTERNAL_ERROR": (500, "Terjadi kesalahan di server. Coba lagi nanti."),
    "DATABASE_UNAVAILABLE": (503, "Server sedang tidak bisa mengakses database. Coba lagi nanti."),
    "PASSWORD_RESET_UNAVAILABLE": (503, "Layanan pemulihan kata sandi belum tersedia. Hubungi pengelola aplikasi."),

    # Autentikasi & akun
    "AUTH_REQUIRED": (401, "Silakan login terlebih dahulu."),
    "TOKEN_INVALID": (401, "Sesi login sudah berakhir. Silakan login kembali."),
    "INVALID_CREDENTIALS": (401, "Email/username atau password salah."),
    "ACCOUNT_INACTIVE": (403, "Akun sedang tidak aktif."),
    "EMAIL_TAKEN": (409, "Email sudah terdaftar."),
    "USERNAME_TAKEN": (409, "Username sudah dipakai."),
    "WRONG_CURRENT_PASSWORD": (400, "Password lama tidak cocok."),
    "PASSWORD_UNCHANGED": (400, "Password baru harus berbeda dari password lama."),
    "INVALID_RESET_TOKEN": (400, "Token reset tidak valid, sudah dipakai, atau sudah kedaluwarsa."),

    # Dashboard admin
    "ADMIN_REQUIRED": (403, "Halaman ini khusus admin."),
    "USER_NOT_FOUND": (404, "Akun tidak ditemukan."),
    "ADMIN_ACCOUNT_LOCKED": (403, "Akun admin tidak bisa diubah atau dinonaktifkan dari dashboard."),

    # Sesi perangkat
    "SESSION_NOT_FOUND": (404, "Session tidak ditemukan atau sudah kedaluwarsa."),
    "SESSION_INVALID": (400, "Session tidak ditemukan atau sudah kedaluwarsa."),
    "SESSION_FORBIDDEN": (403, "Session ini milik akun lain. Silakan login dengan akun pemiliknya."),

    # Scan / OCR
    "INVALID_IMAGE": (400, "File yang dikirim harus berupa gambar (JPG/PNG)."),
    "IMAGE_TOO_LARGE": (413, "Ukuran gambar terlalu besar."),
    "NO_ARABIC_TEXT": (422, "Teks Arab tidak ditemukan. Pastikan kotak scan berisi tulisan Arab yang jelas."),
    "GUEST_AUTH_CONFLICT": (400, "Mode tamu tidak dapat digunakan bersama sesi akun."),
    "OCR_UNAVAILABLE": (503, "Layanan pengenalan teks sedang tidak tersedia. Coba lagi nanti."),
    "OCR_TIMEOUT": (504, "Pengenalan teks terlalu lama. Coba lagi."),

    # Terjemahan
    "TRANSLATION_UNAVAILABLE": (503, "Terjemahan untuk teks ini belum tersedia."),
    "TRANSLATION_TIMEOUT": (504, "Layanan terjemahan terlalu lama merespons. Coba lagi."),
    "TRANSLATION_INVALID_RESPONSE": (502, "Respons layanan terjemahan tidak valid."),

    # Data belajar
    "HISTORY_NOT_FOUND": (404, "Riwayat scan tidak ditemukan."),
    "VOCAB_NOT_FOUND": (404, "Kosakata tidak ditemukan."),
    "QUIZ_NOT_ENOUGH_VOCAB": (409, "Kosakata di server belum cukup untuk membuat kuis (minimal 4 kata)."),
    "QUIZ_NO_HISTORY": (409, "Belum ada riwayat scan untuk dijadikan soal. Scan beberapa kata dulu."),
    "QUIZ_NOT_ENOUGH_QUESTIONS": (409, "Bank soal belum cukup untuk membuat kuis (minimal 4 soal)."),
    "QUESTION_NOT_FOUND": (404, "Soal tidak ditemukan."),
    "IDEMPOTENCY_CONFLICT": (409, "Permintaan kuis berbeda memakai kode penyimpanan yang sama."),
    "QUESTION_BANK_FULL": (409, "Bank soal sudah penuh (maksimal 200 soal). Hapus soal lama dulu."),
    "QUESTION_IMAGE_NOT_ALLOWED": (400, "Gambar hanya bisa diunggah untuk soal Matching Gambar."),
}

# Untuk HTTPException bawaan FastAPI/Starlette yang tidak memakai AppError (misal route
# tidak ada) agar tetap punya error_code.
_STATUS_TO_CODE = {
    400: "BAD_REQUEST",
    401: "AUTH_REQUIRED",
    404: "NOT_FOUND",
    405: "METHOD_NOT_ALLOWED",
    429: "RATE_LIMITED",
}

_VALIDATION_MESSAGES = {
    "missing": "Wajib diisi.",
    "string_too_short": "Minimal {min_length} karakter.",
    "string_too_long": "Maksimal {max_length} karakter.",
    "too_short": "Minimal {min_length} item.",
    "too_long": "Maksimal {max_length} item.",
    "greater_than_equal": "Nilai minimal {ge}.",
    "less_than_equal": "Nilai maksimal {le}.",
    "int_parsing": "Harus berupa angka bulat.",
    "bool_parsing": "Harus bernilai true atau false.",
    "string_type": "Harus berupa teks.",
    "json_invalid": "Format JSON tidak valid.",
    "literal_error": "Pilihan tidak valid. Pilihan yang tersedia: {expected}.",
    "enum": "Pilihan tidak valid. Pilihan yang tersedia: {expected}.",
    "value_error": "Format tidak valid.",
}


class AppError(Exception):
    """Error yang sengaja dilempar endpoint. Status dan pesan bawaan diambil dari katalog."""

    def __init__(
        self,
        error_code: str,
        message: Optional[str] = None,
        errors: Optional[list[dict[str, Any]]] = None,
        headers: Optional[dict[str, str]] = None,
    ):
        self.status_code, default_message = ERROR_CATALOG[error_code]
        self.error_code = error_code
        self.message = message or default_message
        self.errors = errors
        self.headers = headers
        super().__init__(self.message)


def _request_id(request: Request) -> Optional[str]:
    return getattr(request.state, "request_id", None)


def _json(request: Request, status_code: int, error_code: str, message: str,
          errors=None, headers=None) -> JSONResponse:
    body = error_response(status_code, error_code, message, errors, _request_id(request))
    return JSONResponse(status_code=status_code, content=body, headers=headers)


def _validation_message(err: dict) -> str:
    template = _VALIDATION_MESSAGES.get(err.get("type", ""))
    if template is None:
        return err.get("msg", "Nilai tidak valid.")
    try:
        return template.format(**(err.get("ctx") or {}))
    except (KeyError, IndexError):
        return err.get("msg", "Nilai tidak valid.")


async def _app_error_handler(request: Request, exc: AppError):
    return _json(request, exc.status_code, exc.error_code, exc.message, exc.errors, exc.headers)


async def _http_exception_handler(request: Request, exc: StarletteHTTPException):
    error_code = _STATUS_TO_CODE.get(exc.status_code, f"HTTP_{exc.status_code}")
    if error_code in ERROR_CATALOG:
        message = ERROR_CATALOG[error_code][1]
    else:
        message = str(exc.detail)
    return _json(request, exc.status_code, error_code, message, headers=getattr(exc, "headers", None))


async def _validation_handler(request: Request, exc: RequestValidationError):
    errors = []
    for err in exc.errors():
        loc = [str(part) for part in err.get("loc", ())]
        # loc[0] adalah lokasi (body/query/path/form); sisanya nama field
        field = ".".join(loc[1:]) if len(loc) > 1 else ".".join(loc)
        errors.append({"field": field, "message": _validation_message(err)})

    status_code, message = ERROR_CATALOG["VALIDATION_ERROR"]
    return _json(request, status_code, "VALIDATION_ERROR", message, errors)


async def _rate_limit_handler(request: Request, exc: RateLimitExceeded):
    logger.warning(f"Rate limit exceeded pada {request.method} {request.url.path}: {exc.detail}")
    status_code, message = ERROR_CATALOG["RATE_LIMITED"]
    return _json(request, status_code, "RATE_LIMITED", message)


async def _database_error_handler(request: Request, exc: OperationalError):
    logger.error(f"Database tidak bisa diakses: {exc.orig}")
    status_code, message = ERROR_CATALOG["DATABASE_UNAVAILABLE"]
    return _json(request, status_code, "DATABASE_UNAVAILABLE", message)


async def _unhandled_error_handler(request: Request, exc: Exception):
    # Detail error sudah dicatat middleware log_requests; ke klien cukup pesan umum.
    status_code, message = ERROR_CATALOG["INTERNAL_ERROR"]
    return _json(request, status_code, "INTERNAL_ERROR", message)


def register_error_handlers(app: FastAPI) -> None:
    app.add_exception_handler(AppError, _app_error_handler)
    app.add_exception_handler(StarletteHTTPException, _http_exception_handler)
    app.add_exception_handler(RequestValidationError, _validation_handler)
    app.add_exception_handler(RateLimitExceeded, _rate_limit_handler)
    app.add_exception_handler(OperationalError, _database_error_handler)
    app.add_exception_handler(Exception, _unhandled_error_handler)
