# Pengiriman instruksi reset password. Selama layanan email belum tersedia, token hanya
# dicetak ke log server dan tidak pernah ikut dalam response API, sehingga hanya orang
# yang punya akses ke server yang bisa membacanya.

from app.core.config import settings


def deliver_password_reset(email: str, raw_token: str, expires_minutes: int) -> None:
    if settings.RESET_TOKEN_IN_RESPONSE:
        return

    print(f"[Password Reset] email={email} token={raw_token} berlaku={expires_minutes} menit")
