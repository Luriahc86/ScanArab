# Penyimpanan gambar soal Matching di folder UPLOAD_DIR, disajikan lewat /uploads/...
# PNG transparan disimpan sebagai PNG; gambar tanpa transparansi disimpan sebagai JPEG.
# Rotasi EXIF dibetulkan dan metadata dibuang.
#
# ponytail: disk lokal satu server; pindah ke object storage (S3/Cloudinary) kalau backend
#           dijalankan lebih dari satu instance.

import os
import uuid
import io
from pathlib import Path
from typing import Optional

from fastapi import Request
from loguru import logger
from PIL import Image, ImageOps

from app.core.config import settings
from app.services.image_service import preprocess_image_for_ocr

UPLOAD_ROOT = Path(settings.UPLOAD_DIR or Path(__file__).parents[2] / "uploads").resolve()
QUESTION_IMAGE_MAX_DIM = 1024


def save_image(question_id: int, image_bytes: bytes) -> str:
    """Simpan gambar, kembalikan path relatif terhadap UPLOAD_DIR."""
    with Image.open(io.BytesIO(image_bytes)) as image:
        oriented = ImageOps.exif_transpose(image)
        rgba = oriented.convert("RGBA")
        transparent = rgba.getchannel("A").getextrema()[0] < 255
        if transparent:
            rgba.thumbnail((QUESTION_IMAGE_MAX_DIM, QUESTION_IMAGE_MAX_DIM), Image.Resampling.LANCZOS)
            buffer = io.BytesIO()
            rgba.save(buffer, format="PNG", optimize=True)
            processed = buffer.getvalue()
            extension = "png"
        else:
            processed, _ = preprocess_image_for_ocr(image_bytes, max_dim=QUESTION_IMAGE_MAX_DIM)
            extension = "jpg"
    relative = f"questions/{question_id}-{uuid.uuid4().hex[:8]}.{extension}"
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
    if not relative:
        return None
    if settings.PUBLIC_BASE_URL:
        return f"{settings.PUBLIC_BASE_URL}/uploads/{relative}"
    return str(request.url_for("uploads", path=relative))
