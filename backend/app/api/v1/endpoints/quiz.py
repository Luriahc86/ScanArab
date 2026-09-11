from datetime import datetime
from fastapi import APIRouter, Query

router = APIRouter()

@router.get("/quiz/vocab")
async def get_quiz_vocab(
    limit: int = Query(5, ge=1, le=20),
    category: str = Query("general")
):
    questions = [
        {
            "id": 1,
            "question_type": "arabic_to_indonesian",
            "word_arabic": "كِتَابٌ",
            "phonetic": "kitābun",
            "correct_answer": "Buku",
            "options": ["Buku", "Pena", "Meja", "Pintu"]
        },
        {
            "id": 2,
            "question_type": "arabic_to_indonesian",
            "word_arabic": "قَلَمٌ",
            "phonetic": "qalamun",
            "correct_answer": "Pena",
            "options": ["Pena", "Buku", "Sekolah", "Rumah"]
        },
        {
            "id": 3,
            "question_type": "indonesian_to_arabic",
            "question_text": "Apa bahasa Arab dari 'Sekolah'?",
            "correct_answer": "مَدْرَسَةٌ",
            "options": ["مَدْرَسَةٌ", "بَيْتٌ", "مَسْجِدٌ", "بَابٌ"]
        }
    ]
    return {
        "status": "success",
        "code": 200,
        "message": "Quiz generated",
        "data": {
            "quiz_id": "qz_sample",
            "questions": questions[:limit]
        },
        "meta": {
            "timestamp": datetime.utcnow().isoformat() + "Z"
        }
    }

