# Model ORM tabel users. Kolom password_changed_at dipakai untuk mematikan token akses
# lama secara otomatis setiap kali password berubah. Kolom role membedakan user biasa dan
# admin; nilainya hanya bisa diubah lewat script app.db.make_admin, bukan lewat API.

from sqlalchemy import Column, Integer, String, Boolean, DateTime
from sqlalchemy.orm import relationship
from app.core.database import Base
from app.utils.clock import utc_now

class User(Base):
    __tablename__ = 'users'

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String(255), unique=True, nullable=False, index=True)
    username = Column(String(50), unique=True, nullable=False, index=True)
    hashed_password = Column(String(255), nullable=False)
    full_name = Column(String(100), nullable=True)
    is_active = Column(Boolean, default=True, nullable=False)
    role = Column(String(20), default='user', server_default='user', nullable=False)
    password_changed_at = Column(DateTime, default=utc_now, nullable=True)
    created_at = Column(DateTime, default=utc_now, nullable=False)
    updated_at = Column(DateTime, default=utc_now, onupdate=utc_now, nullable=False)

    sessions = relationship('Session', back_populates='user', cascade='all, delete-orphan')
    reset_tokens = relationship('PasswordResetToken', back_populates='user', cascade='all, delete-orphan')
