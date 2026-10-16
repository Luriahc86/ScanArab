from evaluation.metrics import character_error_rate, levenshtein_distance, normalize_text, word_error_rate


def test_normalization_is_nfc_and_whitespace_only() -> None:
    assert normalize_text("  كِتاب\u00a0\nجديد  ") == "كِتاب جديد"


def test_levenshtein_distance() -> None:
    assert levenshtein_distance(list("كتاب"), list("كتبا")) == 2


def test_character_and_word_error_rate() -> None:
    character_distance, character_count, cer = character_error_rate("كتاب جديد", "كتاب قديم")
    word_distance, word_count, wer = word_error_rate("كتاب جديد", "كتاب قديم")
    assert (character_distance, character_count) == (2, 9)
    assert cer == 2 / 9
    assert (word_distance, word_count, wer) == (1, 2, 0.5)
