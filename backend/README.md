# 🖥️ MufradatAR Backend Service

Backend REST API untuk aplikasi MufradatAR berbasis **FastAPI** dan inferensi model **QARI-OCR** (GGUF via `llama-cpp-python`) serta terjemahan **NLLB-200**.

---

## 🚀 Cara Menjalankan (Local Development)

### 1. Buat Virtual Environment
```bash
python -m venv .venv
# Windows:
.venv\Scripts\activate
# Linux/macOS:
source .venv/bin/activate
```

### 2. Install Dependensi
```bash
pip install -r requirements.txt
```

### 3. Jalankan Server FastAPI
```bash
uvicorn app.main:app --reload --port 8000
```

Buka dokumentasi interaktif Swagger di:
👉 `http://localhost:8000/docs`

---

## 🐳 Menjalankan dengan Docker

```bash
docker build -t mufradatar-backend .
docker run -p 8000:8000 mufradatar-backend
```

