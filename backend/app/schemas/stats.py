# Skema Pydantic statistik belajar milik satu user/sesi: total keseluruhan, aktivitas
# per hari dalam satu minggu, dan ringkasan kuis.

from datetime import date

from pydantic import BaseModel, Field

from app.schemas.quiz import QuizStats


class DayActivity(BaseModel):
    date: date
    label: str = Field(description="Nama hari singkat: Sen, Sel, Rab, Kam, Jum, Sab, Min")
    scans: int


class WeekActivity(BaseModel):
    start_date: date = Field(description="Senin")
    end_date: date = Field(description="Minggu")
    total_scans: int
    unique_words: int = Field(description="Jumlah kata berbeda yang di-scan minggu ini")
    days: list[DayActivity] = Field(description="Selalu 7 item, Senin sampai Minggu")


class StatsOut(BaseModel):
    total_scans: int
    unique_words: int
    week: WeekActivity
    quiz: QuizStats
