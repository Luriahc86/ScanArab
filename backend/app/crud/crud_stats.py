# Operasi database untuk tabel usage_stats: agregat harian jumlah scan,
# jumlah kata unik yang baru masuk kamus, dan rata-rata latensi pengenalan.

from datetime import date

from sqlalchemy.orm import Session as DBSession

from app.models.usage_stats import UsageStats


def record_scan(db: DBSession, latency_ms: int, is_new_word: bool) -> UsageStats:
    today = date.today()
    stats = db.query(UsageStats).filter(UsageStats.log_date == today).one_or_none()

    if stats is None:
        stats = UsageStats(
            log_date=today,
            total_scans=0,
            unique_words=0,
            avg_latency_ms=0.0
        )
        db.add(stats)
        db.flush()

    previous_total = stats.total_scans
    new_total = previous_total + 1
    stats.avg_latency_ms = ((stats.avg_latency_ms * previous_total) + latency_ms) / new_total
    stats.total_scans = new_total

    if is_new_word:
        stats.unique_words += 1

    db.flush()
    return stats
