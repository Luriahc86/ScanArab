"""Canonical paths for generated evaluation artifacts."""

from pathlib import Path


EVALUATION_ROOT = Path(__file__).resolve().parent
ARTIFACTS_ROOT = EVALUATION_ROOT / "artifacts"
GENERAL_BASELINE_ROOT = ARTIFACTS_ROOT / "general_50"


def artifact_root(name: str) -> Path:
    """Return a named generated-artifact directory below the evaluation root."""
    if not name or Path(name).name != name:
        raise ValueError("Artifact names must be a single directory name.")
    return ARTIFACTS_ROOT / name
