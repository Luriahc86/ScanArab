"""Explicit, manual downloader for local NLLB model files.

Running this script is the only code path that downloads model weights. The API and
pytest suite never invoke it.
"""

from __future__ import annotations

import argparse
from pathlib import Path


def main() -> int:
    parser = argparse.ArgumentParser(description="Download NLLB-200 files to a local service directory.")
    parser.add_argument("--model-id", default="facebook/nllb-200-distilled-600M")
    parser.add_argument(
        "--destination",
        default=str(Path(__file__).resolve().parents[1] / "models" / "nllb-200-distilled-600M"),
    )
    args = parser.parse_args()

    from huggingface_hub import snapshot_download

    destination = Path(args.destination).expanduser().resolve()
    destination.mkdir(parents=True, exist_ok=True)
    snapshot_download(repo_id=args.model_id, local_dir=str(destination))
    print(f"Model files downloaded to: {destination}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
