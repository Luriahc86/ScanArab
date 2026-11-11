# Skema Pydantic untuk alur autentikasi: registrasi, login, ganti password,
# lupa dan reset password, pembaruan profil, serta bentuk data user yang dikirim ke klien.

from datetime import datetime
from typing import Optional

from pydantic import BaseModel, ConfigDict, EmailStr, Field, field_validator
from app.utils.person_name import normalize_person_name

PASSWORD_MIN_LENGTH = 8
PASSWORD_MAX_LENGTH = 72


class RegisterRequest(BaseModel):
    email: EmailStr
    username: str = Field(min_length=3, max_length=50)
    password: str = Field(min_length=PASSWORD_MIN_LENGTH, max_length=PASSWORD_MAX_LENGTH)
    full_name: str = Field(max_length=100)
    device_info: Optional[str] = Field(default=None, max_length=255)

    @field_validator("full_name")
    @classmethod
    def validate_name(cls, value: str) -> str:
        return normalize_person_name(value)


class LoginRequest(BaseModel):
    identifier: str = Field(min_length=3, max_length=255)
    password: str = Field(min_length=1, max_length=PASSWORD_MAX_LENGTH)
    device_info: Optional[str] = Field(default=None, max_length=255)


class ChangePasswordRequest(BaseModel):
    current_password: str = Field(min_length=1, max_length=PASSWORD_MAX_LENGTH)
    new_password: str = Field(min_length=PASSWORD_MIN_LENGTH, max_length=PASSWORD_MAX_LENGTH)
    device_info: Optional[str] = Field(default=None, max_length=255)


class ForgotPasswordRequest(BaseModel):
    email: EmailStr


class ResetPasswordRequest(BaseModel):
    token: str
    new_password: str = Field(min_length=PASSWORD_MIN_LENGTH, max_length=PASSWORD_MAX_LENGTH)


class LogoutRequest(BaseModel):
    all_devices: bool = Field(default=False, description="true = keluarkan juga semua HP lain")


class UpdateProfileRequest(BaseModel):
    full_name: Optional[str] = Field(default=None, max_length=100)
    username: Optional[str] = Field(default=None, min_length=3, max_length=50)

    @field_validator("full_name")
    @classmethod
    def validate_name(cls, value: Optional[str]) -> Optional[str]:
        return normalize_person_name(value) if value is not None else None


class UserOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    email: EmailStr
    username: str
    full_name: Optional[str] = None
    is_active: bool
    # [FE] "admin" -> tampilkan dashboard admin setelah login, "user" -> halaman biasa.
    role: str
    created_at: datetime


class AuthData(BaseModel):
    access_token: str
    token_type: str = "bearer"
    expires_in: int
    session_id: str
    user: UserOut


class ForgotPasswordData(BaseModel):
    email: EmailStr
    # Hanya muncul bila RESET_TOKEN_IN_RESPONSE=true (khusus pengujian lokal)
    reset_token: Optional[str] = None
    expires_in: Optional[int] = None
