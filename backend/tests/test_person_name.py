import unittest

from pydantic import ValidationError
from app.schemas.user import RegisterRequest, UpdateProfileRequest
from app.schemas.admin import AdminUserCreate, AdminUserUpdate


class PersonNameTest(unittest.TestCase):
    def test_normalizes_each_word_for_registration_and_edits(self):
        for schema in (RegisterRequest, AdminUserCreate):
            model = schema(email="test@example.com", username="example", password="password123", full_name="  budi   santoso  ")
            self.assertEqual(model.full_name, "Budi Santoso")
        for schema in (UpdateProfileRequest, AdminUserUpdate):
            self.assertEqual(schema(full_name="éka putri").full_name, "Éka Putri")

    def test_rejects_short_names_digits_and_symbols(self):
        for value in ("", "ab", "A B", "Budi2", "Budi!", "Budi-Santoso"):
            with self.subTest(value=value), self.assertRaises(ValidationError):
                UpdateProfileRequest(full_name=value)

    def test_names_are_required_when_creating_accounts(self):
        for schema in (RegisterRequest, AdminUserCreate):
            with self.assertRaises(ValidationError):
                schema(email="test@example.com", username="example", password="password123")


if __name__ == "__main__":
    unittest.main()
