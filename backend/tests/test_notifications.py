from unittest.mock import MagicMock
import smtplib
import pytest

from app.core.config import settings
from app.core.errors import AppError
from app.services.notification_service import deliver_password_reset
from tests.test_admin import admin_api


def test_unconfigured_email_returns_503_for_any_account(admin_api, monkeypatch):
    client, *_ = admin_api
    monkeypatch.setattr(settings, "RESET_TOKEN_IN_RESPONSE", False)
    monkeypatch.setattr(settings, "SMTP_HOST", "")
    for email in ("user@example.com", "unknown@example.com"):
        response = client.post("/api/v1/auth/forgot-password", json={"email": email})
        assert response.status_code == 503
        assert response.json()["error_code"] == "EMAIL_UNAVAILABLE"


@pytest.mark.parametrize("implicit_tls", [False, True])
def test_smtp_delivery_without_network(monkeypatch, implicit_tls):
    for key, value in dict(RESET_TOKEN_IN_RESPONSE=False, SMTP_HOST="smtp.example.com",
                           SMTP_PORT=465 if implicit_tls else 587, SMTP_FROM="scan@example.com",
                           SMTP_USERNAME="mailer", SMTP_PASSWORD="test-only",
                           SMTP_STARTTLS=True, SMTP_SSL=implicit_tls).items():
        monkeypatch.setattr(settings, key, value)
    factory = MagicMock()
    monkeypatch.setattr(smtplib, "SMTP_SSL" if implicit_tls else "SMTP", factory)
    deliver_password_reset("user@example.com", "test-reset-code", 15)
    client = factory.return_value.__enter__.return_value
    client.login.assert_called_once_with("mailer", "test-only")
    message = client.send_message.call_args.args[0]
    assert message["To"] == "user@example.com"
    assert "test-reset-code" in message.get_content()
    assert "15 menit" in message.get_content()
    assert client.starttls.call_count == (0 if implicit_tls else 1)


def test_smtp_failure_is_explicit(monkeypatch):
    monkeypatch.setattr(settings, "RESET_TOKEN_IN_RESPONSE", False)
    monkeypatch.setattr(settings, "SMTP_HOST", "smtp.example.com")
    monkeypatch.setattr(settings, "SMTP_FROM", "scan@example.com")
    monkeypatch.setattr(settings, "SMTP_SSL", False)
    monkeypatch.setattr(smtplib, "SMTP", MagicMock(side_effect=OSError("offline")))
    with pytest.raises(AppError) as error:
        deliver_password_reset("user@example.com", "private-code", 30)
    assert error.value.error_code == "EMAIL_UNAVAILABLE"
