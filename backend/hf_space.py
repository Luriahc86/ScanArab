# Titik masuk untuk HuggingFace Space (SDK Gradio, gratis). Space Gradio hanya menjalankan
# satu berkas Python dan meneruskan port 7860 ke publik, jadi berkas ini langsung
# menyalakan FastAPI dengan uvicorn tanpa memakai Gradio sama sekali.

import os

import uvicorn

if __name__ == "__main__":
    uvicorn.run(
        "app.main:app",
        host="0.0.0.0",
        port=int(os.getenv("PORT", "7860")),
        proxy_headers=True,
        forwarded_allow_ips="*",
    )
