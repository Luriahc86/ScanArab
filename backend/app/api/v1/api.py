# Perakitan seluruh router versi 1 menjadi satu api_router yang dipasang di main.py.

from fastapi import APIRouter

from app.api.v1.endpoints import (
    auth,
    health,
    history,
    quiz,
    recognize,
    session,
    stats,
    translate,
    vocabulary,
)

api_router = APIRouter()

api_router.include_router(health.router, tags=["Health"])
api_router.include_router(auth.router, tags=["Auth"])
api_router.include_router(session.router, tags=["Session"])
api_router.include_router(recognize.router, tags=["OCR & Recognition"])
api_router.include_router(translate.router, tags=["Translation"])
api_router.include_router(history.router, tags=["History"])
api_router.include_router(vocabulary.router, tags=["Vocabulary"])
api_router.include_router(quiz.router, tags=["Quiz"])
api_router.include_router(stats.router, tags=["Statistics"])

from app.api.v1.endpoints import admin
api_router.include_router(admin.router, tags=["Admin"])
api_router.include_router(admin.images_router, tags=["Quiz images"])
