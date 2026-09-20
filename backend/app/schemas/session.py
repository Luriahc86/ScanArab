# Skema Pydantic untuk sesi perangkat. Sesi adalah identitas yang dipakai
# scan_history dan quiz_attempt, dan bisa dibuat dengan atau tanpa akun login.

from datetime import datetime
from typing import Optional

from pydantic import BaseModel, ConfigDict, Field


class SessionCreateRequest(BaseModel):
    device_info: Optional[str] = Field(default=None, max_length=255)


class SessionOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    session_id: str
    user_id: Optional[int] = None
    device_info: Optional[str] = None
    created_at: datetime
    expired_at: Optional[datetime] = None
