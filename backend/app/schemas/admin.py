# Skema Pydantic untuk dashboard admin: tambah dan ubah akun user. Sengaja tidak ada
# field "role", karena admin tidak boleh menjadikan akun lain admin lewat API.

from typing import Optional

from pydantic import BaseModel, EmailStr, Field, field_validator
from app.utils.person_name import normalize_person_name

from app.schemas.user import PASSWORD_MAX_LENGTH, PASSWORD_MIN_LENGTH


class AdminUserCreate(BaseModel):
    email: EmailStr
    username: str = Field(min_length=3, max_length=50)
    password: str = Field(min_length=PASSWORD_MIN_LENGTH, max_length=PASSWORD_MAX_LENGTH)
    full_name: str = Field(max_length=100)

    @field_validator("full_name")
    @classmethod
    def validate_name(cls, value: str) -> str:
        return normalize_person_name(value)


class AdminUserUpdate(BaseModel):
    # [FE] Kirim hanya field yang diubah. Field yang tidak dikirim dibiarkan apa adanya.
    email: Optional[EmailStr] = None
    username: Optional[str] = Field(default=None, min_length=3, max_length=50)
    full_name: Optional[str] = Field(default=None, max_length=100)
    password: Optional[str] = Field(
        default=None,
        min_length=PASSWORD_MIN_LENGTH,
        max_length=PASSWORD_MAX_LENGTH,
        description="Isi untuk mereset password user. User itu otomatis keluar dari semua HP."
    )
    is_active: Optional[bool] = Field(default=None, description="true = aktifkan kembali akun")

    @field_validator("full_name")
    @classmethod
    def validate_name(cls, value: Optional[str]) -> Optional[str]:
        return normalize_person_name(value) if value is not None else None
