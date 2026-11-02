from datetime import datetime
from typing import Literal, Optional

from pydantic import BaseModel, ConfigDict, Field, model_validator


AdminQuestionType = Literal["multiple_choice", "matching_image"]


class AdminQuizQuestionCreate(BaseModel):
    question_type: AdminQuestionType
    arabic_text: str = Field(min_length=1, max_length=255)
    indonesian_text: Optional[str] = Field(default=None, max_length=255)
    transliteration: Optional[str] = Field(default=None, max_length=255)
    options: Optional[list[str]] = Field(default=None, min_length=4, max_length=6)
    correct_answer: Optional[str] = Field(default=None, max_length=255)
    image_url: Optional[str] = Field(default=None, max_length=500)

    @model_validator(mode="after")
    def validate_question_fields(self):
        if self.question_type == "multiple_choice":
            if not self.indonesian_text:
                raise ValueError("indonesian_text wajib diisi untuk pilihan ganda.")
            if not self.options or not self.correct_answer:
                raise ValueError("options dan correct_answer wajib diisi untuk pilihan ganda.")
            if self.correct_answer.casefold() not in {option.casefold() for option in self.options}:
                raise ValueError("correct_answer harus termasuk dalam options.")
        return self


class AdminQuizQuestionUpdate(BaseModel):
    question_type: Optional[AdminQuestionType] = None
    arabic_text: Optional[str] = Field(default=None, min_length=1, max_length=255)
    indonesian_text: Optional[str] = Field(default=None, max_length=255)
    transliteration: Optional[str] = Field(default=None, max_length=255)
    options: Optional[list[str]] = Field(default=None, min_length=4, max_length=6)
    correct_answer: Optional[str] = Field(default=None, max_length=255)
    image_url: Optional[str] = Field(default=None, max_length=500)
    is_active: Optional[bool] = None


class AdminQuizQuestionOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    question_type: AdminQuestionType
    arabic_text: str
    indonesian_text: Optional[str] = None
    transliteration: Optional[str] = None
    options: Optional[list[str]] = None
    correct_answer: Optional[str] = None
    image_url: Optional[str] = None
    is_active: bool
    created_at: datetime
    updated_at: datetime
