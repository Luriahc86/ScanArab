# Titik masuk untuk Vercel (serverless). Vercel menjalankan objek ASGI bernama "app"
# dari berkas ini; seluruh request diarahkan ke sini oleh vercel.json.

from app.main import app  # noqa: F401
