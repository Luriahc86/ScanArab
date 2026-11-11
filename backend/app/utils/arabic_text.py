# Utilitas teks Arab: membuang harakat (tanda baca vokal) agar kata bisa dicocokkan
# dengan kolom vocab_cache.word yang disimpan tanpa harakat.

import re
import unicodedata

_HARAKAT_PATTERN = re.compile(r"[ً-ٰٟۖ-ۭ]")
_ARABIC_PATTERN = re.compile(r"[؀-ۿݐ-ݿࢠ-ࣿ]")


def strip_harakat(text: str) -> str:
    return _HARAKAT_PATTERN.sub("", text).strip()


def contains_harakat(text: str) -> bool:
    return any(
        unicodedata.category(character).startswith("M")
        and 0x0600 <= ord(character) <= 0x08FF
        for character in text
    )


def contains_arabic(text: str) -> bool:
    return bool(_ARABIC_PATTERN.search(text))


def is_arabic_script_text(text: str) -> bool:
    """Require an Arabic letter and reject letters in other scripts; allow marks and punctuation."""
    has_arabic_letter = False
    for char in text:
        if unicodedata.category(char).startswith("L"):
            if "ARABIC" not in unicodedata.name(char, ""):
                return False
            has_arabic_letter = True
    return has_arabic_letter
