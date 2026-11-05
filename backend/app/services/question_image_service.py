# Penyimpanan gambar soal Matching di folder UPLOAD_DIR, disajikan lewat /uploads/...
# Gambar selalu di-encode ulang ke JPEG (rotasi EXIF dibetulkan, metadata dibuang),
# jadi file yang tersimpan bukan file mentah kiriman klien.
#
# ponytail: disk lokal satu server; pindah ke object storage (S3/Cloudinary) kalau backend
#           dijalankan lebih dari satu instance.

import os
import uuid
from pathlib import Path
from typing import Optional

from fastapi import Request
from loguru import logger

from app.core.config import settings
from app.services.image_service import preprocess_image_for_ocr

UPLOAD_ROOT = Path(settings.UPLOAD_DIR or Path(__file__).parents[2] / "uploads").resolve()
QUESTION_IMAGE_MAX_DIM = 1024


def save_image(question_id: int, image_bytes: bytes) -> str:
    """Simpan gambar, kembalikan path relatif terhadap UPLOAD_DIR."""
    processed, _ = preprocess_image_for_ocr(image_bytes, max_dim=QUESTION_IMAGE_MAX_DIM)
    relative = f"questions/{question_id}-{uuid.uuid4().hex[:8]}.jpg"
    target = UPLOAD_ROOT / relative
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(processed)
    return relative


def delete_image(relative: Optional[str]) -> None:
    if not relative:
        return
    try:
        os.remove(UPLOAD_ROOT / relative)
    except FileNotFoundError:
        pass
    except OSError as e:
        logger.warning(f"Gagal menghapus gambar soal {relative}: {e}")


def image_url(request: Request, relative: Optional[str]) -> Optional[str]:
    return str(request.url_for("uploads", path=relative)) if relative else None
