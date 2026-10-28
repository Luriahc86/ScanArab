# Soal diambil dari bank questions milik admin. Jawaban dinilai kembali di server
# sebelum disimpan. Kuis matching memakai ID gambar sebagai jawaban pasangan.

import random
from typing import Literal

from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session as DBSession

from app.api.deps import SCOPE_ERRORS, Scope, get_scope
from app.core.database import get_db
from app.core.errors import AppError
from app.crud import crud_quiz, crud_vocabulary
from app.models.quiz_attempt import QuizAttempt
from app.models.scan_history import ScanHistory
from app.models.question import Question
from app.schemas.common import ApiResponse, error_responses
from app.schemas.quiz import (
    QuizAnswerResult,
    QuizOut,
    QuizQuestionOut,
    QuizStats,
    QuizSubmitOut,
    QuizSubmitRequest,
    QuizSummaryOut,
)
from app.utils.clock import local_day_start_utc, local_now
from app.utils.response import success_response

router = APIRouter()

OPTION_COUNT = 4
RECENT_WINDOW = 10
QUESTION_TYPES = ("arabic_to_indonesian", "indonesian_to_arabic")


def _answer_of(vocab: Question, question_type: str) -> str:
    if question_type == "matching_image":
        return str(vocab.word_id)
    return vocab.meaning if question_type == "arabic_to_indonesian" else vocab.harakat_text


def _same_answer(a: str, b: str) -> bool:
    return a.strip().casefold() == b.strip().casefold()


def _build_question(number: int, vocab: Question, question_type: str, pool: list[Question]):
    answer = _answer_of(vocab, question_type)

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
        word_id=vocab.word_id,
        question_type=question_type,
        prompt=vocab.harakat_text if is_arabic_prompt else vocab.meaning,
        phonetic_transliteration=vocab.phonetic if is_arabic_prompt else None,
        options=options,
        correct_answer=answer,
        image_url=f"admin-images/{vocab.word_id}" if vocab.image else None,
    )


def _stats(answered: int, correct: int) -> QuizStats:
    accuracy = round(correct * 100 / answered) if answered else 0
    return QuizStats(answered=answered, correct=correct, accuracy=accuracy)


@router.get(
    "/quiz/vocab",
    response_model=ApiResponse[QuizOut],
    summary="Buat soal kuis pilihan ganda",
    responses=error_responses("QUIZ_NOT_ENOUGH_VOCAB", "QUIZ_NO_HISTORY", *SCOPE_ERRORS),
)
def get_quiz_vocab(
    limit: int = Query(5, ge=1, le=20, description="Jumlah soal"),
    question_type: Literal["arabic_to_indonesian", "indonesian_to_arabic", "mixed"] = Query(
        "mixed", description="mixed = jenis soal diacak per nomor"
    ),
    source: Literal["all", "history"] = Query(
        "all", description="all = seluruh kamus, history = hanya kata yang pernah di-scan user"
    ),
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    pool = db.query(Question).filter(Question.quiz_type == "multiple_choice").all()
    if len(pool) < OPTION_COUNT:
        raise AppError("QUIZ_NOT_ENOUGH_VOCAB")

    if source == "history":
        scanned_ids = crud_vocabulary.scanned_word_ids(db, scope.filter(ScanHistory.session_id))
        scanned_words = crud_vocabulary.get_by_ids(db, list(scanned_ids))
        texts = {v.harakat_text for v in scanned_words.values()}
        targets = [vocab for vocab in pool if vocab.harakat_text in texts]
        if not targets:
            raise AppError("QUIZ_NO_HISTORY")
    else:
        targets = pool

    questions: list[QuizQuestionOut] = []
    for vocab in random.sample(targets, len(targets)):
        chosen_type = random.choice(QUESTION_TYPES) if question_type == "mixed" else question_type
        question = _build_question(len(questions) + 1, vocab, chosen_type, pool)
        if question is not None:
            questions.append(question)
        if len(questions) == limit:
            break

    if not questions:
        raise AppError("QUIZ_NOT_ENOUGH_VOCAB")

    # Jumlah soal bisa lebih sedikit dari limit kalau kata di kamus/riwayat belum banyak.
    data = QuizOut(questions=questions)
    return success_response("Soal kuis berhasil dibuat", data.model_dump(mode="json"))


@router.post(
    "/quiz/submit",
    response_model=ApiResponse[QuizSubmitOut],
    summary="Kirim jawaban kuis dan dapatkan nilai",
    responses=error_responses("VOCAB_NOT_FOUND", *SCOPE_ERRORS),
)
def submit_quiz(
    payload: QuizSubmitRequest,
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    vocab_by_id = {q.word_id: q for q in db.query(Question).filter(Question.word_id.in_([a.word_id for a in payload.answers]))}
    missing = sorted({a.word_id for a in payload.answers} - vocab_by_id.keys())
    if missing:
        raise AppError("VOCAB_NOT_FOUND", message=f"Kosakata dengan word_id {missing} tidak ditemukan.")

    results: list[QuizAnswerResult] = []
    for answer in payload.answers:
        question = vocab_by_id[answer.word_id]
        if (question.quiz_type == "matching_image") != (answer.question_type == "matching_image"):
            raise AppError("BAD_REQUEST", message="Jenis jawaban tidak sesuai dengan jenis soal.")
        correct_answer = _answer_of(question, answer.question_type)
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
    db.commit()

    correct = sum(r.is_correct for r in results)
    data = QuizSubmitOut(
        total=len(results),
        correct=correct,
        score=round(correct * 100 / len(results)),
        results=results,
    )
    return success_response("Jawaban kuis tersimpan", data.model_dump(mode="json"))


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
    today_start = local_day_start_utc(local_now().date())

    data = QuizSummaryOut(
        overall=_stats(*crud_quiz.count_answers(db, owner)),
        recent=_stats(len(recent), sum(recent)),
        today=_stats(*crud_quiz.count_answers(db, owner, since=today_start)),
    )
    return success_response("Ringkasan kuis", data.model_dump(mode="json"))


@router.get("/quiz/matching")
def get_matching(scope: Scope = Depends(get_scope), db: DBSession = Depends(get_db)):
    from app.api.v1.endpoints.admin import question_data
    pool = db.query(Question).filter(Question.quiz_type == "matching_image", Question.image.is_not(None)).all()
    return success_response("Soal gambar", [question_data(q) for q in pool])
