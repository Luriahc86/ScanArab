# Titik impor tunggal seluruh model agar Base.metadata lengkap saat tabel dibuat.

from app.core.database import Base
from app.models import (
    User,
    Session,
    PasswordResetToken,
    VocabCache,
    ScanHistory,
    QuizAttempt,
    QuizQuestion,
    QuizSubmission,
    UsageStats,
)
