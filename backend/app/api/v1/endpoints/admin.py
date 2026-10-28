import io
import hashlib
from typing import Optional, Literal

from fastapi import APIRouter, Depends, UploadFile, File, Response
from PIL import Image, UnidentifiedImageError
from pydantic import BaseModel, ConfigDict, Field, model_validator
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.api.deps import get_current_user
from app.core.database import get_db
from app.core.errors import AppError
from app.models.user import User
from app.models.question import Question
from app.schemas.user import UserOut
from app.utils.response import success_response


def require_admin(user: User = Depends(get_current_user)):
    if not user.is_admin:
        raise AppError("ADMIN_REQUIRED")
    return user


router = APIRouter(prefix="/admin", dependencies=[Depends(require_admin)])
images_router = APIRouter()


class QuestionInput(BaseModel):
    model_config = ConfigDict(str_strip_whitespace=True, extra="forbid")
    harakat_text: str = Field(min_length=1, max_length=150)
    meaning: str = Field(default="", max_length=255)
    phonetic: Optional[str] = Field(default=None, max_length=150)
    quiz_type: Literal["multiple_choice", "matching_image"] = "multiple_choice"

    @model_validator(mode="after")
    def validate_quiz_fields(self):
        if self.quiz_type == "multiple_choice" and not self.meaning:
            raise ValueError("Arti/jawaban wajib diisi untuk pilihan ganda.")
        if self.quiz_type == "matching_image":
            self.meaning = ""
            self.phonetic = None
        return self



def question_data(q):
    version = hashlib.sha256(q.image).hexdigest()[:12] if q.image else None
    return dict(quiz_type=q.quiz_type, word_id=q.word_id, harakat_text=q.harakat_text, meaning=q.meaning,
                phonetic=q.phonetic, image_url=f"admin-images/{q.word_id}?v={version}" if q.image else None)


def find_question(db, question_id):
    q = db.get(Question, question_id)
    if q is None:
        raise AppError("NOT_FOUND", message="Soal tidak ditemukan.")
    return q


def find_account(db, user_id):
    user = db.get(User, user_id)
    if user is None:
        raise AppError("NOT_FOUND", message="Akun tidak ditemukan.")
    if user.is_admin:
        raise AppError("ADMIN_PROTECTED")
    return user


def commit(db):
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise AppError("BAD_REQUEST", message="Email atau username sudah dipakai.")


@router.get("/questions")
def list_questions(db: Session = Depends(get_db)):
    return success_response("Bank soal", [question_data(q) for q in db.query(Question).order_by(Question.word_id)])


@router.post("/questions")
def create_question(payload: QuestionInput, db: Session = Depends(get_db)):
    # Serialize capacity checks with account writes on PostgreSQL.
    db.query(User).filter(User.is_admin.is_(True)).with_for_update().all()
    if db.query(Question).count() >= 70:
        raise AppError("BAD_REQUEST", message="Bank soal maksimal 70 soal.")
    q = Question(**payload.model_dump())
    db.add(q)
    commit(db)
    return success_response("Soal ditambahkan", question_data(q))


@router.get("/questions/{question_id}")
def get_question(question_id: int, db: Session = Depends(get_db)):
    return success_response("Detail soal", question_data(find_question(db, question_id)))


@router.put("/questions/{question_id}")
def update_question(question_id: int, payload: QuestionInput, db: Session = Depends(get_db)):
    q = find_question(db, question_id)
    for key, value in payload.model_dump().items():
        setattr(q, key, value)
    commit(db)
    return success_response("Soal diperbarui", question_data(q))


@router.delete("/questions/{question_id}")
def delete_question(question_id: int, db: Session = Depends(get_db)):
    db.delete(find_question(db, question_id))
    commit(db)
    return success_response("Soal dihapus")


@router.post("/questions/{question_id}/image")
async def upload_image(question_id: int, image: UploadFile = File(...), db: Session = Depends(get_db)):
    q = find_question(db, question_id)
    raw = await image.read(5 * 1024 * 1024 + 1)
    if len(raw) > 5 * 1024 * 1024:
        raise AppError("IMAGE_TOO_LARGE")
    try:
        with Image.open(io.BytesIO(raw)) as source:
            if source.format not in ("JPEG", "PNG", "WEBP") or source.width * source.height > 20_000_000:
                raise AppError("INVALID_IMAGE")
            source.thumbnail((1600, 1600))
            out = io.BytesIO()
            source.convert("RGB").save(out, "JPEG", quality=85)
            q.image = out.getvalue()
    except (UnidentifiedImageError, OSError, ValueError, Image.DecompressionBombError):
        raise AppError("INVALID_IMAGE")
    commit(db)
    return success_response("Gambar tersimpan", question_data(q))


@router.delete("/questions/{question_id}/image")
def delete_image(question_id: int, db: Session = Depends(get_db)):
    q = find_question(db, question_id)
    q.image = None
    commit(db)
    return success_response("Gambar dihapus", question_data(q))


@images_router.get("/admin-images/{question_id}")
def get_image(question_id: int, db: Session = Depends(get_db)):
    q = find_question(db, question_id)
    if not q.image:
        raise AppError("NOT_FOUND")
    return Response(q.image, media_type="image/jpeg", headers={"Cache-Control": "no-cache"})


@router.get("/accounts")
def list_accounts(db: Session = Depends(get_db)):
    return success_response("Daftar akun", [UserOut.model_validate(u).model_dump(mode="json")
        for u in db.query(User).filter(User.is_admin.is_(False)).order_by(User.id)])


@router.get("/accounts/{user_id}")
def get_account(user_id: int, db: Session = Depends(get_db)):
    return success_response("Detail akun", UserOut.model_validate(find_account(db, user_id)).model_dump(mode="json"))


@router.delete("/accounts/{user_id}")
def delete_account(user_id: int, db: Session = Depends(get_db)):
    user = find_account(db, user_id)
    db.delete(user)
    commit(db)
    return success_response("Akun dihapus")
