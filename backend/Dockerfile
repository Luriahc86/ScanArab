FROM python:3.11-slim

# Dependensi sistem untuk OpenCV dan kompilasi paket
RUN apt-get update && apt-get install -y --no-install-recommends \
    build-essential \
    libgl1 \
    libglib2.0-0 \
    && rm -rf /var/lib/apt/lists/*

# HuggingFace Spaces menjalankan container sebagai user non-root (uid 1000), jadi
# folder aplikasi harus milik user itu agar berkas log bisa ditulis.
RUN useradd -m -u 1000 user
WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY --chown=user . .
USER user

# PORT bisa diganti platform hosting (Render/Railway mengisinya otomatis).
ENV PORT=8000
EXPOSE 8000

CMD ["sh", "-c", "uvicorn app.main:app --host 0.0.0.0 --port ${PORT} --proxy-headers --forwarded-allow-ips='*'"]
