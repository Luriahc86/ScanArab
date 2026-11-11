import unittest
from unittest.mock import patch

from starlette.requests import Request

from app.core.config import settings
from app.core.limiter import get_real_client_ip
from app.services.question_image_service import image_url


class PublicServerTest(unittest.TestCase):
    def test_public_images_use_canonical_https_url(self):
        request = Request({"type": "http", "headers": [(b"host", b"untrusted.example")],
                           "scheme": "http", "server": ("127.0.0.1", 8001)})
        with patch.object(settings, "PUBLIC_BASE_URL", "https://example.ts.net"):
            self.assertEqual(image_url(request, "questions/test.png"),
                             "https://example.ts.net/uploads/questions/test.png")
            self.assertIsNone(image_url(request, None))

    def test_public_rate_limit_ignores_untrusted_headers(self):
        request = Request({"type": "http", "headers": [(b"cf-connecting-ip", b"203.0.113.1"),
                           (b"x-forwarded-for", b"203.0.113.2")], "client": ("198.51.100.8", 123)})
        with patch.object(settings, "PUBLIC_SERVER_MODE", True):
            self.assertEqual(get_real_client_ip(request), "198.51.100.8")


if __name__ == "__main__":
    unittest.main()
