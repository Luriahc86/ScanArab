"""Validation for human-readable full names, separate from usernames and email."""
import unicodedata


def normalize_person_name(value: str) -> str:
    value = unicodedata.normalize("NFC", value)
    if any(not (char == " " or char.isalpha() or unicodedata.category(char).startswith("M")) for char in value):
        raise ValueError("Nama hanya boleh berisi huruf dan spasi.")
    words = [word for word in value.split(" ") if word]
    if any(not word[0].isalpha() for word in words):
        raise ValueError("Setiap kata pada nama harus diawali huruf.")
    if sum(char.isalpha() for char in value) < 3:
        raise ValueError("Nama harus memiliki minimal 3 huruf.")
    result = " ".join(word[0].upper() + word[1:] for word in words)
    if len(result) > 100:
        raise ValueError("Nama maksimal 100 karakter.")
    return result
