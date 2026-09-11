from fastapi import APIRouter
from app.api.v1.endpoints import recognize, translate, history, quiz, health

api_router = APIRouter()

api_router.include_router(health.router, tags=["Health"])
api_router.include_router(recognize.router, tags=["OCR & Recognition"])
api_router.include_router(translate.router, tags=["Translation"])
api_router.include_router(history.router, tags=["History"])
api_router.include_router(quiz.router, tags=["Quiz"])

