# Skema Pydantic riwayat scan. Satu item riwayat = satu kali scan, dengan data kata
# diambil dari kamus vocab_cache.

from datetime import datetime
from typing import Optional

from pydantic import BaseModel, Field

from app.models.scan_history import ScanHistory
from app.schemas.vocabulary import VocabOut


class HistoryItemOut(BaseModel):
    id: int
    scanned_at: datetime = Field(description="Waktu scan dalam UTC")
    confidence_score: float
    # [FE] vocab bisa null kalau saat scan terjemahannya gagal, sehingga kata itu tidak
    #      masuk kamus. Tampilkan sebagai "Kata tidak dikenali" atau sembunyikan saja.
    vocab: Optional[VocabOut] = None

    @classmethod
    def from_model(cls, scan: ScanHistory) -> "HistoryItemOut":
        return cls(
            id=scan.id,
            scanned_at=scan.scanned_at,
            confidence_score=scan.confidence,
            vocab=VocabOut.from_model(scan.vocab) if scan.vocab else None,
        )


class DeletedOut(BaseModel):
    id: int
