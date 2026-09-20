# Pembungkus model OCR Qari. Selama berkas GGUF belum tersedia, layanan ini jatuh ke mode
# tiruan yang selalu mengembalikan kata yang sama; keadaan itu dicatat sebagai peringatan
# keras agar tidak ada yang mengira pengenalan teks sudah benar-benar bekerja.

import re
import json
from typing import Dict, Any
from loguru import logger
from PIL import Image
from app.core.config import settings

MOCK_WARNING = (
    "MODE TIRUAN AKTIF: model OCR tidak dimuat, setiap scan akan mengembalikan kata yang "
    "sama. Hasil pengenalan TIDAK NYATA."
)

class QariOcrService:
    def __init__(self):
        self.model = None
        # Lazy loading model saat pertama kali request atau saat explicitly diinisialisasi
        self._is_loaded = False

    @property
    def is_mock(self) -> bool:
        return not self._is_loaded or self.model is None

    def load_model(self):
        """Inisialisasi llama-cpp-python jika model file tersedia"""
        if self._is_loaded:
            return
        try:
            from llama_cpp import Llama
            self.model = Llama(
                model_path=settings.MODEL_PATH,
                n_ctx=settings.MODEL_CONTEXT_SIZE,
                n_threads=settings.MODEL_THREADS,
                verbose=False
            )
            self._is_loaded = True
            logger.success(f"Model OCR dimuat dari {settings.MODEL_PATH}")
        except Exception as e:
            logger.error(f"Model OCR gagal dimuat dari {settings.MODEL_PATH}: {e}")
            logger.warning(MOCK_WARNING)

    def extract_text(self, pil_image: Image.Image) -> Dict[str, Any]:
        """Ekstrak teks Arab dari citra input"""
        if not self._is_loaded or self.model is None:
            # Mock default output untuk testing & development jika model GGUF belum diunduh
            return {
                "word_raw": "كتاب",
                "harakat": "كِتَابٌ",
                "phonetic": "kitābun",
                "part_of_speech": "noun",
                "confidence": 0.95
            }

        messages = [
            {
                "role": "system",
                "content": (
                    "You are an expert Arabic OCR engine. Output ONLY valid JSON containing: "
                    "'word_raw', 'harakat', 'phonetic', 'part_of_speech', 'confidence'."
                )
            },
            {
                "role": "user",
                "content": "Extract and transcribe the Arabic text in this image with full diacritics/harakat."
            }
        ]

        response = self.model.create_chat_completion(
            messages=messages,
            temperature=0.1,
            max_tokens=256
        )
        raw_output = response["choices"][0]["message"]["content"].strip()
        return self._parse_output(raw_output)

    def _parse_output(self, raw: str) -> Dict[str, Any]:
        cleaned = re.sub(r'```(?:json)?', '', raw).strip('` \n')
        try:
            data = json.loads(cleaned)
            if "harakat" in data:
                return data
        except Exception as e:
            logger.warning(f"Jawaban model bukan JSON yang sah ({e}), memakai penyaring regex")

        # Fallback regex
        arabic_pattern = r'[\u0600-\u06FF\u0750-\u077F\u08A0-\u08FF]+'
        matches = re.findall(arabic_pattern, raw)
        if matches:
            harakat = matches[0]
            word_raw = re.sub(r'[\u064B-\u065F\u0670]', '', harakat)
            return {
                "word_raw": word_raw,
                "harakat": harakat,
                "phonetic": "",
                "part_of_speech": "noun",
                "confidence": 0.85
            }

        return {
            "word_raw": "",
            "harakat": "",
            "phonetic": "",
            "part_of_speech": "",
            "confidence": 0.0
        }

ocr_service = QariOcrService()

