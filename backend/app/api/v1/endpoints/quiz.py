# Endpoint kuis. Soal Pilihan Ganda dan Matching Gambar diambil acak dari bank soal yang
# diisi admin (tabel quiz_question, lihat endpoints/admin_questions.py). Jawaban dinilai
# ulang di server, lalu disimpan ke quiz_attempt untuk ringkasan performa dan statistik.
#
# [FE] Alur layar Quiz Pilihan Ganda:
#      1. GET /quiz/vocab?limit=10                 -> dapat daftar soal
#      2. Tampilkan "prompt" + "options". correct_answer sudah ikut dikirim supaya FE bisa
#         langsung kasih warna benar/salah tanpa menunggu server.
#      3. Setelah soal terakhir, POST /quiz/submit berisi semua jawaban sekaligus
#         (word_id, question_type, selected_answer) -> dapat skor 0-100.
#      4. Layar Quiz ("Performa Terakhir") dan Home ("Progress Quiz") ambil dari
#         GET /quiz/summary.
#      Kalau user keluar di tengah kuis, cukup jangan panggil submit; tidak ada yang tersimpan.
# [FE] Alur layar Matching Kata-Gambar:
#      1. GET /quiz/matching?limit=4  -> pairs (tulisan Arab) + images (diacak terpisah)
#      2. POST /quiz/matching/submit berisi {question_id, selected_image_id} per pasangan.
# [FE] Error 409 QUIZ_NOT_ENOUGH_QUESTIONS: bank soal belum diisi admin (minimal 4 soal
#      per jenis). QUIZ_NO_HISTORY: belum ada soal yang cocok dengan kata hasil scan.
#      Tampilkan message-nya, jangan tampilkan layar kuis kosong.

import random
import hashlib
from uuid import uuid4
from typing import Literal, Optional

from fastapi import APIRouter, Depends, Header, Query, Request
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session as DBSession

from app.api.deps import SCOPE_ERRORS, Scope, get_scope
from app.core.database import get_db
from app.core.errors import AppError
from app.crud import crud_question, crud_quiz, crud_vocabulary
from app.models.quiz_attempt import QuizAttempt
from app.models.quiz_question import QuizQuestion
from app.models.quiz_submission import QuizSubmission
from app.models.scan_history import ScanHistory
from app.schemas.common import ApiResponse, error_responses
from app.schemas.quiz import (
    MatchingAnswerResult,
    MatchingImageOut,
    MatchingPairOut,
    MatchingQuizOut,
    MatchingSubmitOut,
    MatchingSubmitRequest,
    MatchingLatestStats,
    QuizAnswerResult,
    QuizOut,
    QuizQuestionOut,
    QuizStats,
    QuizSubmitOut,
    QuizSubmitRequest,
    QuizSummaryOut,
)
from app.services.question_image_service import image_url
from app.utils.arabic_text import strip_harakat
from app.utils.clock import local_day_start_utc, local_now
from app.utils.response import success_response

router = APIRouter()

OPTION_COUNT = 4
RECENT_WINDOW = 10
QUESTION_TYPES = ("arabic_to_indonesian", "indonesian_to_arabic")


def _claim_submission(db: DBSession, scope: Scope, kind: str, request_key: Optional[str], payload):
    """Kunci unik membuat hasil dan percobaan disimpan sekali per sesi."""
    if request_key is None:
        return None, None
    digest = hashlib.sha256(payload.model_dump_json().encode("utf-8")).hexdigest()
    session_id = scope.session.session_id
    record = QuizSubmission(session_id=session_id, kind=kind,
                            request_key=request_key, payload_hash=digest)
    try:
        db.add(record)
        db.flush()
        return record, None
    except IntegrityError:
        db.rollback()
        existing = db.query(QuizSubmission).filter_by(
            session_id=session_id, kind=kind, request_key=request_key
        ).one()
        if existing.payload_hash != digest:
            raise AppError("IDEMPOTENCY_CONFLICT")
        if existing.result is None:
            raise AppError("DATABASE_UNAVAILABLE")
        return None, existing.result


def _answer_of(question: QuizQuestion, question_type: str) -> str:
    return question.meaning if question_type == "arabic_to_indonesian" else question.arabic


def _same_answer(a: str, b: str) -> bool:
    return a.strip().casefold() == b.strip().casefold()


def _build_question(number: int, bank: QuizQuestion, question_type: str, pool: list[QuizQuestion]):
    answer = _answer_of(bank, question_type)

    distractors: list[str] = []
    for other in random.sample(pool, len(pool)):
        candidate = _answer_of(other, question_type)
        if not _same_answer(candidate, answer) and not any(_same_answer(candidate, d) for d in distractors):
            distractors.append(candidate)
        if len(distractors) == OPTION_COUNT - 1:
            break

    if len(distractors) < OPTION_COUNT - 1:
        return None

    options = distractors + [answer]
    random.shuffle(options)

    is_arabic_prompt = question_type == "arabic_to_indonesian"
    return QuizQuestionOut(
        question_id=number,
        word_id=bank.id,
        question_type=question_type,
        prompt=bank.arabic if is_arabic_prompt else bank.meaning,
        phonetic_transliteration=bank.transliteration if is_arabic_prompt else None,
        options=options,
        correct_answer=answer,
    )


def _stats(answered: int, correct: int) -> QuizStats:
    accuracy = round(correct * 100 / answered) if answered else 0
    return QuizStats(answered=answered, correct=correct, accuracy=accuracy)


@router.get(
    "/quiz/vocab",
    response_model=ApiResponse[QuizOut],
    summary="Buat soal kuis pilihan ganda",
    responses=error_responses("QUIZ_NOT_ENOUGH_QUESTIONS", "QUIZ_NO_HISTORY", *SCOPE_ERRORS),
)
def get_quiz_vocab(
    limit: int = Query(5, ge=1, le=20, description="Jumlah soal"),
    question_type: Literal["arabic_to_indonesian", "indonesian_to_arabic", "mixed"] = Query(
        "mixed", description="mixed = jenis soal diacak per nomor"
    ),
    source: Literal["all", "history"] = Query(
        "all", description="all = seluruh bank soal, history = hanya soal yang katanya pernah di-scan user"
    ),
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    pool = crud_question.multiple_choice_pool(db)
    if len(pool) < OPTION_COUNT:
        raise AppError("QUIZ_NOT_ENOUGH_QUESTIONS")

    if source == "history":
        scanned_ids = crud_vocabulary.scanned_word_ids(db, scope.filter(ScanHistory.session_id))
        scanned_words = {vocab.word for vocab in crud_vocabulary.get_by_ids(db, list(scanned_ids)).values()}
        targets = [bank for bank in pool if strip_harakat(bank.arabic) in scanned_words]
        if not targets:
            raise AppError("QUIZ_NO_HISTORY")
    else:
        targets = pool

    questions: list[QuizQuestionOut] = []
    for bank in random.sample(targets, len(targets)):
        chosen_type = random.choice(QUESTION_TYPES) if question_type == "mixed" else question_type
        question = _build_question(len(questions) + 1, bank, chosen_type, pool)
        if question is not None:
            questions.append(question)
        if len(questions) == limit:
            break

    if not questions:
        raise AppError("QUIZ_NOT_ENOUGH_QUESTIONS")

    # Jumlah soal bisa lebih sedikit dari limit kalau bank soal/riwayat belum banyak.
    data = QuizOut(questions=questions)
    return success_response("Soal kuis berhasil dibuat", data.model_dump(mode="json"))


@router.post(
    "/quiz/submit",
    response_model=ApiResponse[QuizSubmitOut],
    summary="Kirim jawaban kuis dan dapatkan nilai",
    responses=error_responses("QUESTION_NOT_FOUND", *SCOPE_ERRORS),
)
def submit_quiz(
    payload: QuizSubmitRequest,
    idempotency_key: Optional[str] = Header(None, alias="Idempotency-Key", min_length=1, max_length=64),
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    record, cached = _claim_submission(db, scope, "vocab", idempotency_key, payload)
    if cached is not None:
        return success_response("Jawaban kuis tersimpan", cached)
    requested = {a.word_id for a in payload.answers}
    bank_by_id = {
        qid: q for qid, q in crud_question.get_by_ids(db, list(requested)).items()
        if q.type == "multiple_choice"
    }
    missing = sorted(requested - bank_by_id.keys())
    if missing:
        raise AppError("QUESTION_NOT_FOUND", message=f"Soal dengan word_id {missing} tidak ditemukan.")

    results: list[QuizAnswerResult] = []
    for answer in payload.answers:
        correct_answer = _answer_of(bank_by_id[answer.word_id], answer.question_type)
        is_correct = _same_answer(answer.selected_answer, correct_answer)

        crud_quiz.create_attempt(
            db,
            session_id=scope.session.session_id,
            question_type=answer.question_type,
            selected_answer=answer.selected_answer,
            correct_answer=correct_answer,
            is_correct=is_correct,
        )
        results.append(QuizAnswerResult(
            word_id=answer.word_id,
            question_type=answer.question_type,
            selected_answer=answer.selected_answer,
            correct_answer=correct_answer,
            is_correct=is_correct,
        ))
    correct = sum(r.is_correct for r in results)
    data = QuizSubmitOut(
        total=len(results),
        correct=correct,
        score=round(correct * 100 / len(results)),
        results=results,
    )
    if record is not None:
        record.result = data.model_dump(mode="json")
    db.commit()
    return success_response("Jawaban kuis tersimpan", data.model_dump(mode="json"))


@router.get(
    "/quiz/matching",
    response_model=ApiResponse[MatchingQuizOut],
    summary="Buat soal Matching Kata-Gambar",
    responses=error_responses("QUIZ_NOT_ENOUGH_QUESTIONS", *SCOPE_ERRORS),
)
def get_quiz_matching(
    request: Request,
    limit: int = Query(4, ge=OPTION_COUNT, le=10, description="Jumlah pasangan"),
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    pool = crud_question.matching_pool(db)
    if len(pool) < OPTION_COUNT:
        raise AppError("QUIZ_NOT_ENOUGH_QUESTIONS")

    chosen = random.sample(pool, min(limit, len(pool)))
    images = [MatchingImageOut(image_id=q.id, image_url=image_url(request, q.image_path)) for q in chosen]
    random.shuffle(images)

    data = MatchingQuizOut(
        pairs=[MatchingPairOut(question_id=q.id, arabic=q.arabic, transliteration=q.transliteration) for q in chosen],
        images=images,
    )
    return success_response("Soal matching berhasil dibuat", data.model_dump(mode="json"))


@router.get("/guest/quiz/vocab", response_model=ApiResponse[QuizOut], summary="Soal pilihan ganda tanpa sesi")
def guest_quiz_vocab(
    limit: int = Query(10, ge=1, le=20),
    db: DBSession = Depends(get_db),
):
    return get_quiz_vocab(limit=limit, question_type="arabic_to_indonesian", source="all", scope=None, db=db)


@router.get("/guest/quiz/matching", response_model=ApiResponse[MatchingQuizOut], summary="Soal matching tanpa sesi")
def guest_quiz_matching(request: Request, limit: int = Query(4, ge=4, le=10), db: DBSession = Depends(get_db)):
    return get_quiz_matching(request=request, limit=limit, scope=None, db=db)


@router.post(
    "/quiz/matching/submit",
    response_model=ApiResponse[MatchingSubmitOut],
    summary="Kirim jawaban Matching Kata-Gambar dan dapatkan nilai",
    responses=error_responses("QUESTION_NOT_FOUND", *SCOPE_ERRORS),
)
def submit_quiz_matching(
    payload: MatchingSubmitRequest,
    idempotency_key: Optional[str] = Header(None, alias="Idempotency-Key", min_length=1, max_length=64),
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    record, cached = _claim_submission(db, scope, "matching", idempotency_key or f"auto-{uuid4().hex}", payload)
    if cached is not None:
        return success_response("Jawaban matching tersimpan", cached)
    requested = {a.question_id for a in payload.answers}
    found = {
        qid for qid, q in crud_question.get_by_ids(db, list(requested)).items()
        if q.type == "matching_image"
    }
    missing = sorted(requested - found)
    if missing:
        raise AppError("QUESTION_NOT_FOUND", message=f"Soal dengan question_id {missing} tidak ditemukan.")

    results: list[MatchingAnswerResult] = []
    for answer in payload.answers:
        is_correct = answer.selected_image_id == answer.question_id
        crud_quiz.create_attempt(
            db,
            session_id=scope.session.session_id,
            question_type="matching_image",
            selected_answer=str(answer.selected_image_id),
            correct_answer=str(answer.question_id),
            is_correct=is_correct,
        )
        results.append(MatchingAnswerResult(
            question_id=answer.question_id,
            selected_image_id=answer.selected_image_id,
            correct_image_id=answer.question_id,
            is_correct=is_correct,
        ))
    correct = len({r.question_id for r in results if r.is_correct})
    data = MatchingSubmitOut(
        total=len(results),
        correct=correct,
        score=round(correct * 100 / len(results)),
        results=results,
    )
    if record is not None:
        record.result = data.model_dump(mode="json")
    db.commit()
    return success_response("Jawaban matching tersimpan", data.model_dump(mode="json"))


@router.get(
    "/quiz/summary",
    response_model=ApiResponse[QuizSummaryOut],
    summary="Ringkasan performa kuis",
    responses=error_responses(*SCOPE_ERRORS),
)
def get_quiz_summary(scope: Scope = Depends(get_scope), db: DBSession = Depends(get_db)):
    # [FE] Kalau "Progress Quiz 3/10" di Home maksudnya target harian, pakai today.answered
    #      sebagai angka kiri. Angka target (10) belum ada di backend; kabari backend kalau
    #      target perlu disimpan per user.
    # [NEXT] quiz_attempt belum punya kolom pengelompokan per kuis, jadi "performa terakhir"
    #        dihitung dari 10 jawaban terakhir, bukan per sesi kuis.
    owner = scope.filter(QuizAttempt.session_id)

    recent = crud_quiz.recent_results(db, owner, RECENT_WINDOW)
    multiple_choice = crud_quiz.recent_results(db, owner, RECENT_WINDOW, QUESTION_TYPES)
    matching_submission = (
        db.query(QuizSubmission)
        .filter(scope.filter(QuizSubmission.session_id), QuizSubmission.kind == "matching", QuizSubmission.result.is_not(None))
        .order_by(QuizSubmission.id.desc())
        .first()
    )
    matching_latest = None
    if matching_submission:
        try:
            matching_latest = MatchingLatestStats.model_validate(matching_submission.result)
        except (ValueError, TypeError):
            pass
    today_start = local_day_start_utc(local_now().date())

    data = QuizSummaryOut(
        overall=_stats(*crud_quiz.count_answers(db, owner)),
        recent=_stats(len(recent), sum(recent)),
        today=_stats(*crud_quiz.count_answers(db, owner, since=today_start)),
        multiple_choice_recent=_stats(len(multiple_choice), sum(multiple_choice)),
        matching_latest=matching_latest,
    )
    return success_response("Ringkasan kuis", data.model_dump(mode="json"))
