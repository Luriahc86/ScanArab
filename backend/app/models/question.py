from sqlalchemy import Column, Integer, String, LargeBinary
from app.core.database import Base


class Question(Base):
    __tablename__ = "questions"
    __table_args__ = {"sqlite_autoincrement": True}

    word_id = Column(Integer, primary_key=True)
    harakat_text = Column(String(150), nullable=False)
    meaning = Column(String(255), nullable=False)
    phonetic = Column(String(150), nullable=True)
    quiz_type = Column(String(30), nullable=False, default="multiple_choice", server_default="multiple_choice")
    image = Column(LargeBinary, nullable=True)
