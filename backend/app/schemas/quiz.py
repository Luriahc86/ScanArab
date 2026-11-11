# Skema Pydantic kuis: soal Pilihan Ganda dan Matching Gambar yang diambil dari bank soal
# admin, jawaban yang dikirim klien, hasil penilaian, dan ringkasan performa.

from typing import Literal, Optional

from pydantic import BaseModel, Field

QuestionType = Literal["arabic_to_indonesian", "indonesian_to_arabic"]


class QuizQuestionOut(BaseModel):
    question_id: int = Field(description="Nomor urut soal dalam satu kuis (1, 2, 3, ...)")
    word_id: int = Field(
        description="ID soal di bank soal; kirim balik saat submit. Nama field dipertahankan "
                    "dari versi kamus supaya aplikasi tidak perlu diubah."
    )
    question_type: QuestionType
    prompt: str = Field(
        description="Teks yang ditanyakan: tulisan Arab (arabic_to_indonesian) "
                    "atau arti Indonesia (indonesian_to_arabic)",
        examples=["كِتَابٌ"],
    )
    phonetic_transliteration: Optional[str] = Field(default=None, examples=["Kitābun"])
    options: list[str] = Field(examples=[["Buku", "Pena", "Rumah", "Pintu"]])
    correct_answer: str = Field(examples=["Buku"])


class QuizOut(BaseModel):
    questions: list[QuizQuestionOut]


class QuizAnswerIn(BaseModel):
    word_id: int
    question_type: QuestionType
    selected_answer: str = Field(min_length=1, max_length=255)


class QuizSubmitRequest(BaseModel):
    answers: list[QuizAnswerIn] = Field(min_length=1, max_length=50)


class QuizAnswerResult(BaseModel):
    word_id: int
    question_type: QuestionType
    selected_answer: str
    correct_answer: str
    is_correct: bool


class QuizSubmitOut(BaseModel):
    total: int
    correct: int
    score: int = Field(description="Nilai 0-100")
    results: list[QuizAnswerResult]


class QuizStats(BaseModel):
    answered: int
    correct: int
    accuracy: int = Field(description="Persentase benar 0-100")


class MatchingLatestStats(BaseModel):
    correct: int
    total: int
    score: int = Field(ge=0, le=100, description="Nilai sesi matching terakhir")


class QuizSummaryOut(BaseModel):
    overall: QuizStats
    recent: QuizStats = Field(description="Performa dari 10 jawaban terakhir")
    today: QuizStats = Field(description="Jawaban hari ini (zona waktu WIB)")
    multiple_choice_recent: QuizStats = Field(description="Sepuluh jawaban terakhir Pilihan Ganda")
    matching_latest: Optional[MatchingLatestStats] = Field(default=None, description="Nilai sesi Matching terakhir yang tersimpan")


class MatchingPairOut(BaseModel):
    question_id: int
    arabic: str = Field(examples=["كِتَابٌ"])
    transliteration: Optional[str] = Field(default=None, examples=["Kitābun"])


class MatchingImageOut(BaseModel):
    image_id: int = Field(
        description="Sama dengan question_id pemilik gambar, jadi FE bisa langsung memberi "
                    "warna benar/salah (seperti correct_answer di Pilihan Ganda)."
    )
    image_url: str


class MatchingQuizOut(BaseModel):
    pairs: list[MatchingPairOut]
    images: list[MatchingImageOut] = Field(description="Urutan diacak terpisah dari pairs")


class MatchingAnswerIn(BaseModel):
    question_id: int
    selected_image_id: int


class MatchingSubmitRequest(BaseModel):
    answers: list[MatchingAnswerIn] = Field(
        min_length=1, max_length=10000,
        description="Semua percobaan termasuk jawaban salah dan percobaan ulang.",
    )


class MatchingAnswerResult(BaseModel):
    question_id: int
    selected_image_id: int
    correct_image_id: int
    is_correct: bool


class MatchingSubmitOut(BaseModel):
    total: int = Field(description="Jumlah seluruh percobaan")
    correct: int = Field(description="Jumlah pasangan unik yang berhasil dijawab benar")
    score: int = Field(description="Pasangan benar dibagi seluruh percobaan, dikali 100")
    results: list[MatchingAnswerResult]
