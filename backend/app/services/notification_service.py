"""Pengiriman kode reset melalui SMTP; token respons hanya untuk tes lokal."""
import smtplib
import ssl
from email.message import EmailMessage
from loguru import logger
from app.core.config import settings
from app.core.errors import AppError


def ensure_email_available() -> None:
    if not settings.RESET_TOKEN_IN_RESPONSE and not (settings.SMTP_HOST and settings.SMTP_FROM):
        raise AppError("EMAIL_UNAVAILABLE")


def deliver_password_reset(email: str, raw_token: str, expires_minutes: int) -> None:
    ensure_email_available()
    if settings.RESET_TOKEN_IN_RESPONSE:
        return
    message = EmailMessage()
    message["Subject"] = "Reset kata sandi ScanArab"
    message["From"] = settings.SMTP_FROM
    message["To"] = email
    message.set_content(
        f"Masukkan kode berikut di halaman reset kata sandi ScanArab:\n\n{raw_token}\n\n"
        f"Kode berlaku {expires_minutes} menit. Abaikan jika Anda tidak meminta reset."
    )
    try:
        factory = smtplib.SMTP_SSL if settings.SMTP_SSL else smtplib.SMTP
        kwargs = {"timeout": 15}
        if settings.SMTP_SSL:
            kwargs["context"] = ssl.create_default_context()
        with factory(settings.SMTP_HOST, settings.SMTP_PORT, **kwargs) as client:
            if settings.SMTP_STARTTLS and not settings.SMTP_SSL:
                client.starttls(context=ssl.create_default_context())
            if settings.SMTP_USERNAME:
                client.login(settings.SMTP_USERNAME, settings.SMTP_PASSWORD)
            client.send_message(message)
    except (OSError, smtplib.SMTPException):
        logger.warning("Pengiriman email reset gagal.")
        raise AppError("EMAIL_UNAVAILABLE") from None
