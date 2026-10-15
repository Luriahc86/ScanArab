# Utilitas dan modul Image Preprocessing sisi server untuk OCR kosa kata Arab.
# Menggabungkan Pillow dan OpenCV untuk:
# 1. Validasi keutuhan file citra
# 2. Koreksi orientasi EXIF (dari kamera smartphone Android)
# 3. Penyesuaian dimensi gambar (resize menjaga rasio aspek)
# 4. Peningkatan kontras tanda harakat (opsional via CLAHE OpenCV)
# 5. Kompresi JPEG teroptimasi untuk menghemat latensi transmisi ke modul AI/ML

import io
from typing import Any, Dict, Tuple

import cv2
import numpy as np
from loguru import logger
from PIL import Image, ImageOps


def is_valid_image(image_bytes: bytes) -> bool:
    """
    Memvalidasi apakah bytes yang dikirim merupakan format citra yang valid dan tidak rusak.
    """
    if not image_bytes:
        return False
    try:
        with Image.open(io.BytesIO(image_bytes)) as img:
            img.verify()
        return True
    except Exception:
        return False


def fix_exif_orientation(image: Image.Image) -> Image.Image:
    """
    Menyelaraskan orientasi citra berdasarkan metadata EXIF smartphone.
    Kamera Android kerap menyimpan gambar miring (90/270 derajat) dengan tag orientasi EXIF.
    Fungsi ini merotasi piksel secara fisik agar tegak lurus sebelum OCR.
    """
    try:
        transposed = ImageOps.exif_transpose(image)
        return transposed if transposed is not None else image
    except Exception as e:
        logger.debug(f"Tidak dapat menerapkan exif_transpose: {e}")
        return image


def resize_keep_aspect_ratio(image: Image.Image, max_dim: int = 1280) -> Image.Image:
    """
    Menyesuaikan ukuran citra agar dimensi terpanjang tidak melebihi max_dim,
    tetap mempertahankan rasio aspek asli (tidak terdistorsi).
    """
    width, height = image.size
    if max(width, height) <= max_dim:
        return image

    scale = max_dim / float(max(width, height))
    new_width = max(1, int(round(width * scale)))
    new_height = max(1, int(round(height * scale)))

    # Menggunakan filter LANCZOS untuk mempertahankan ketajaman garis harakat
    return image.resize((new_width, new_height), Image.Resampling.LANCZOS)


def apply_clahe_contrast_enhancement(image: Image.Image) -> Image.Image:
    """
    Meningkatkan kontras lokal teks Arab dan tanda harakat menggunakan OpenCV CLAHE
    pada kanal Luminance (LAB color space).
    """
    rgb_arr = np.array(image)
    bgr = cv2.cvtColor(rgb_arr, cv2.COLOR_RGB2BGR)

    # Konversi ke color space LAB untuk memisahkan kecerahan (L) dan warna (A, B)
    lab = cv2.cvtColor(bgr, cv2.COLOR_BGR2LAB)
    l, a, b = cv2.split(lab)

    clahe = cv2.createCLAHE(clipLimit=2.0, tileGridSize=(8, 8))
    enhanced_l = clahe.apply(l)

    enhanced_lab = cv2.merge((enhanced_l, a, b))
    enhanced_bgr = cv2.cvtColor(enhanced_lab, cv2.COLOR_LAB2BGR)
    enhanced_rgb = cv2.cvtColor(enhanced_bgr, cv2.COLOR_BGR2RGB)

    return Image.fromarray(enhanced_rgb)


def preprocess_image_for_ocr(
    image_bytes: bytes,
    max_dim: int = 1280,
    jpeg_quality: int = 85,
    enhance_contrast: bool = False,
) -> Tuple[bytes, Dict[str, Any]]:
    """
    Pipeline lengkap preprocessing citra sisi server sebelum diteruskan ke service AI / QARI-OCR.

    Tahapan:
    1. Buka citra dan perbaiki rotasi EXIF.
    2. Konversi ke mode warna RGB standar.
    3. Resize ke resolusi optimal (max_dim) dengan menjaga aspect ratio.
    4. (Opsional) Pertajam kontras harakat menggunakan OpenCV CLAHE.
    5. Re-encode ke buffer JPEG teroptimasi untuk memangkas latensi transfer jaringan.

    Returns:
        (processed_bytes, metadata)
    """
    orig_size_bytes = len(image_bytes)

    with Image.open(io.BytesIO(image_bytes)) as pil_img:
        orig_dims = pil_img.size

        # 1. Koreksi orientasi EXIF
        oriented_img = fix_exif_orientation(pil_img)

        # 2. Konversi mode warna ke RGB (menangani RGBA, CMYK, P, dsb.)
        if oriented_img.mode != "RGB":
            oriented_img = oriented_img.convert("RGB")

        # 3. Penyesuaian ukuran (resize menjaga aspect ratio)
        resized_img = resize_keep_aspect_ratio(oriented_img, max_dim=max_dim)

        # 4. Opsional penajaman kontras harakat dengan OpenCV
        if enhance_contrast:
            final_img = apply_clahe_contrast_enhancement(resized_img)
        else:
            final_img = resized_img

        # 5. Kompresi dan simpan ke buffer JPEG teroptimasi
        output_buffer = io.BytesIO()
        final_img.save(
            output_buffer,
            format="JPEG",
            quality=jpeg_quality,
            optimize=True
        )
        processed_bytes = output_buffer.getvalue()
        final_dims = final_img.size

    bytes_saved = orig_size_bytes - len(processed_bytes)
    ratio_saved = round((bytes_saved / orig_size_bytes) * 100, 2) if orig_size_bytes > 0 else 0.0

    metadata = {
        "original_size_bytes": orig_size_bytes,
        "processed_size_bytes": len(processed_bytes),
        "original_dimensions": orig_dims,
        "processed_dimensions": final_dims,
        "bytes_saved": max(0, bytes_saved),
        "ratio_saved_pct": max(0.0, ratio_saved),
        "content_type": "image/jpeg",
        "contrast_enhanced": enhance_contrast,
    }

    logger.debug(
        f"Image preprocessing selesai: {orig_dims} -> {final_dims}, "
        f"{orig_size_bytes}B -> {len(processed_bytes)}B (hemat {ratio_saved}%)"
    )

    return processed_bytes, metadata
