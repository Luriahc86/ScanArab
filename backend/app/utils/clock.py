# Konversi waktu antara UTC (yang disimpan di database) dan waktu lokal pengguna
# (TIMEZONE_OFFSET_HOURS, bawaan WIB) agar "hari ini" dan "minggu ini" di statistik
# mengikuti jam Indonesia, bukan jam server.

from datetime import date, datetime, timedelta

from app.core.config import settings


def _offset() -> timedelta:
    return timedelta(hours=settings.TIMEZONE_OFFSET_HOURS)


def local_now() -> datetime:
    return datetime.utcnow() + _offset()


def to_local(utc_dt: datetime) -> datetime:
    return utc_dt + _offset()


def local_day_start_utc(day: date) -> datetime:
    """Awal hari lokal (00:00) dinyatakan dalam UTC, untuk filter kolom waktu di database."""
    return datetime(day.year, day.month, day.day) - _offset()
