# Utilitas teks Arab: membuang harakat (tanda baca vokal) agar kata bisa dicocokkan
# dengan kolom vocab_cache.word yang disimpan tanpa harakat.

import re

_HARAKAT_PATTERN = re.compile(r"[ً-ٰٟۖ-ۭ]")
_ARABIC_PATTERN = re.compile(r"[؀-ۿݐ-ݿࢠ-ࣿ]")


def strip_harakat(text: str) -> str:
    return _HARAKAT_PATTERN.sub("", text).strip()


def contains_arabic(text: str) -> bool:
    return bool(_ARABIC_PATTERN.search(text))
