# Utilitas citra. is_valid_image dipakai /recognize untuk menolak file rusak sebelum
# dikirim ke service ML.
#
# [ML] preprocess_image (CLAHE + denoise) tidak lagi dipanggil backend, karena
#      preprocessing harus sama persis dengan saat training dan itu ranah tim ML.
#      Silakan salin ke service ML kalau cocok; kalau tidak dipakai, fungsi ini boleh dihapus.

import cv2
import numpy as np
from PIL import Image
import io


def is_valid_image(image_bytes: bytes) -> bool:
    try:
        with Image.open(io.BytesIO(image_bytes)) as img:
            img.verify()
        return True
    except Exception:
        return False


def preprocess_image(image_bytes: bytes, max_dim: int = 768) -> Image.Image:
    """
    Preprocessing citra untuk mempertajam kontras tanda harakat teks Arab.
    """
    nparr = np.frombuffer(image_bytes, np.uint8)
    img = cv2.imdecode(nparr, cv2.IMREAD_COLOR)

    if img is None:
        raise ValueError("Invalid image data")

    # Resize menjaga rasio
    h, w = img.shape[:2]
    if max(h, w) > max_dim:
        scale = max_dim / max(h, w)
        new_w, new_h = int(w * scale), int(h * scale)
        img = cv2.resize(img, (new_w, new_h), interpolation=cv2.INTER_AREA)

    # Terapkan CLAHE pada Luminance untuk mempertajam harakat
    lab = cv2.cvtColor(img, cv2.COLOR_BGR2LAB)
    l, a, b = cv2.split(lab)
    clahe = cv2.createCLAHE(clipLimit=2.0, tileGridSize=(8, 8))
    cl = clahe.apply(l)
    enhanced_lab = cv2.merge((cl, a, b))
    enhanced_bgr = cv2.cvtColor(enhanced_lab, cv2.COLOR_LAB2BGR)

    # Denoise
    denoised = cv2.bilateralFilter(enhanced_bgr, d=5, sigmaColor=50, sigmaSpace=50)

    rgb_img = cv2.cvtColor(denoised, cv2.COLOR_BGR2RGB)
    return Image.fromarray(rgb_img)

