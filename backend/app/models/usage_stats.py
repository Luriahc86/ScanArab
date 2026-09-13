from sqlalchemy import Column, Integer, Date, Float
from app.core.database import Base

class UsageStats(Base):
    __tablename__ = 'usage_stats'

    id = Column(Integer, primary_key=True, autoincrement=True)
    log_date = Column(Date, unique=True, nullable=False, index=True)
    total_scans = Column(Integer, default=0, nullable=False)
    unique_words = Column(Integer, default=0, nullable=False)
    avg_latency_ms = Column(Float, default=0.0, nullable=False)
