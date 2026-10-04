# Skema Pydantic kosakata. Nama field sengaja disamakan dengan respons /recognize
# (word_raw, harakat, translation, phonetic_transliteration, part_of_speech) agar FE
# cukup punya satu data class untuk "kata" di semua layar.

from typing import Optional

from pydantic import BaseModel, Field

from app.models.vocab_cache import VocabCache


class VocabOut(BaseModel):
    word_id: int
    word_raw: str = Field(description="Tulisan Arab tanpa harakat", examples=["كتاب"])
    harakat: str = Field(description="Tulisan Arab lengkap dengan harakat", examples=["كِتَابٌ"])
    translation: str = Field(examples=["Buku"])
    phonetic_transliteration: Optional[str] = Field(default=None, examples=["Kitābun"])
    part_of_speech: Optional[str] = Field(default=None, examples=["noun"])

    @classmethod
    def from_model(cls, vocab: VocabCache) -> "VocabOut":
        return cls(
            word_id=vocab.word_id,
            word_raw=vocab.word,
            harakat=vocab.harakat_text,
            translation=vocab.meaning,
            phonetic_transliteration=vocab.phonetic,
            part_of_speech=vocab.part_of_speech,
        )


class VocabDetailOut(VocabOut):
    hit_count: int = Field(description="Berapa kali kata ini pernah di-scan semua pengguna")
