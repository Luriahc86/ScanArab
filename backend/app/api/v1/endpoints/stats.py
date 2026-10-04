# Endpoint statistik belajar untuk layar Statistik dan kartu "Ringkasan Belajar" di Home.
# Angka dihitung langsung dari scan_history dan quiz_attempt milik user/sesi, dengan
# pembagian hari mengikuti zona waktu TIMEZONE_OFFSET_HOURS (bawaan WIB).
#
# [FE] Grafik "Aktivitas Mingguan": pakai week.days (selalu 7 item Senin-Minggu, hari
#      tanpa scan bernilai 0). "Total minggu ini" = week.total_scans, "36 kata" =
#      week.unique_words. Untuk tombol minggu sebelumnya kirim ?week_offset=1, 2, dst.

from datetime import timedelta

from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session as DBSession

from app.api.deps import SCOPE_ERRORS, Scope, get_scope
from app.core.database import get_db
from app.crud import crud_history, crud_quiz
from app.models.quiz_attempt import QuizAttempt
from app.models.scan_history import ScanHistory
from app.schemas.common import ApiResponse, error_responses
from app.schemas.quiz import QuizStats
from app.schemas.stats import DayActivity, StatsOut, WeekActivity
from app.utils.clock import local_day_start_utc, local_now, to_local
from app.utils.response import success_response

router = APIRouter()

DAY_LABELS = ("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")


@router.get(
    "/stats/me",
    response_model=ApiResponse[StatsOut],
    summary="Statistik belajar (total, mingguan, kuis)",
    responses=error_responses(*SCOPE_ERRORS),
)
def get_my_stats(
    week_offset: int = Query(0, ge=0, le=52, description="0 = minggu ini, 1 = minggu lalu, dst."),
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    scan_owner = scope.filter(ScanHistory.session_id)

    today = local_now().date()
    monday = today - timedelta(days=today.weekday(), weeks=week_offset)
    next_monday = monday + timedelta(days=7)

    rows = crud_history.scans_between(
        db, scan_owner, local_day_start_utc(monday), local_day_start_utc(next_monday)
    )
    per_day = {monday + timedelta(days=i): 0 for i in range(7)}
    for scanned_at, _ in rows:
        per_day[to_local(scanned_at).date()] += 1

    week = WeekActivity(
        start_date=monday,
        end_date=next_monday - timedelta(days=1),
        total_scans=len(rows),
        unique_words=len({word_id for _, word_id in rows if word_id is not None}),
        days=[
            DayActivity(date=day, label=DAY_LABELS[day.weekday()], scans=count)
            for day, count in per_day.items()
        ],
    )

    total_scans, unique_words = crud_history.count_scans(db, scan_owner)
    answered, correct = crud_quiz.count_answers(db, scope.filter(QuizAttempt.session_id))

    data = StatsOut(
        total_scans=total_scans,
        unique_words=unique_words,
        week=week,
        quiz=QuizStats(
            answered=answered,
            correct=correct,
            accuracy=round(correct * 100 / answered) if answered else 0,
        ),
    )
    return success_response("Statistik belajar", data.model_dump(mode="json"))
