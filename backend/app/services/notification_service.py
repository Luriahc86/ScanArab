# Pengiriman instruksi reset password. Selama layanan email belum tersedia, token hanya
# dicatat ke log server dan tidak pernah ikut dalam response API, sehingga hanya orang
# yang punya akses ke server yang bisa membacanya.

from loguru import logger

from app.core.config import settings


def deliver_password_reset(email: str, raw_token: str, expires_minutes: int) -> None:
    if settings.RESET_TOKEN_IN_RESPONSE:
        logger.warning(
            "RESET_TOKEN_IN_RESPONSE aktif: token reset ikut dikirim dalam response API. "
            "Matikan pengaturan ini sebelum aplikasi dipakai orang lain."
        )
        return

    logger.bind(sensitive=True).warning(
        f"[RESET PASSWORD] email={email} token={raw_token} berlaku={expires_minutes} menit"
    )
