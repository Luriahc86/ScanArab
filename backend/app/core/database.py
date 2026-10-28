from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base
from app.core.config import settings

class DatabaseManager:
    _instance = None

    def __new__(cls):
        if cls._instance is None:
            cls._instance = super(DatabaseManager, cls).__new__(cls)
            connect_args = {}
            if settings.DATABASE_URL.startswith("sqlite"):
                connect_args["check_same_thread"] = False

            engine_kwargs = {
                "pool_pre_ping": True,
                "connect_args": connect_args
            }
            if settings.DATABASE_URL.startswith("sqlite") and ":memory:" in settings.DATABASE_URL:
                from sqlalchemy.pool import StaticPool
                engine_kwargs["poolclass"] = StaticPool

            cls._instance.engine = create_engine(
                settings.DATABASE_URL,
                **engine_kwargs
            )
            cls._instance.SessionLocal = sessionmaker(
                autocommit=False,
                autoflush=False,
                bind=cls._instance.engine
            )
        return cls._instance

db_manager = DatabaseManager()
engine = db_manager.engine
SessionLocal = db_manager.SessionLocal
Base = declarative_base()

def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()
