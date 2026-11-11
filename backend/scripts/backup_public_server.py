"""Back up PostgreSQL and matching images to a local, Git-ignored ZIP file."""
import os
import subprocess
import sys
import tempfile
from datetime import datetime
from pathlib import Path
from uuid import uuid4
from zipfile import ZIP_DEFLATED, ZipFile

ROOT = Path(__file__).resolve().parents[2]
BACKUPS = ROOT / "server-backups"
sys.path.insert(0, str(ROOT / "backend"))
from app.services.question_image_service import UPLOAD_ROOT


def main():
    BACKUPS.mkdir(parents=True, exist_ok=True)
    name = f"scanarab-{datetime.now().strftime('%Y%m%d-%H%M%S')}-{uuid4().hex[:8]}.zip"
    target = BACKUPS / name
    with tempfile.TemporaryDirectory(prefix="scanarab-backup-", dir=BACKUPS) as temporary:
        temporary = Path(temporary)
        dump = temporary / "database.dump"
        with dump.open("wb") as out:
            subprocess.run([
                "docker", "exec", "mufradatar_db", "sh", "-c",
                'exec pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc',
            ], stdout=out, check=True)
        with dump.open("rb") as inp:
            subprocess.run(["docker", "exec", "-i", "mufradatar_db", "pg_restore", "--list"],
                           stdin=inp, stdout=subprocess.DEVNULL, check=True)
        archive = temporary / "backup.zip"
        with ZipFile(archive, "w", compression=ZIP_DEFLATED) as z:
            z.write(dump, "database.dump")
            images = UPLOAD_ROOT / "questions"
            if images.exists():
                for image in images.rglob("*"):
                    if image.is_file() and not image.is_symlink():
                        z.write(image, str(Path("uploads/questions") / image.relative_to(images)))
        with ZipFile(archive) as z:
            if z.testzip() is not None or "database.dump" not in z.namelist():
                raise RuntimeError("Verifikasi berkas backup gagal.")
        os.replace(archive, target)
    print(f"Backup lokal siap: {target}")
    print("Simpan salinan aman di perangkat lain; backup ini tidak dienkripsi.")


if __name__ == "__main__":
    main()
