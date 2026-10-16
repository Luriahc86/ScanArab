"""Create evaluation-only preprocessing variants without changing the production OCR pipeline."""

from __future__ import annotations

import argparse
import json
from pathlib import Path

from PIL import Image, ImageEnhance, ImageOps

try:
    from .paths import GENERAL_BASELINE_ROOT
except ImportError:  # Enables: python evaluation/prepare_preprocessing_variants.py
    from paths import GENERAL_BASELINE_ROOT


VARIANT_NAMES = ("baseline", "autocontrast", "contrast_1_3")


def apply_variant(image: Image.Image, variant: str) -> Image.Image:
    """Apply a non-geometric RGB variant while preserving the input dimensions."""
    rgb = image.convert("RGB")
    if variant == "baseline":
        return rgb.copy()
    if variant == "autocontrast":
        return ImageOps.autocontrast(rgb, cutoff=0)
    if variant == "contrast_1_3":
        return ImageEnhance.Contrast(rgb).enhance(1.3)
    raise ValueError(f"Unknown preprocessing variant: {variant}")


def create_variants(input_directory: Path, output_directory: Path) -> dict[str, object]:
    """Write same-sized JPEG copies for controlled A/B preprocessing experiments."""
    images = sorted(path for path in input_directory.glob("*.jpg") if path.is_file())
    if not images:
        raise ValueError(f"No JPEG images were found in {input_directory}")

    dimensions: dict[str, list[int]] = {}
    for variant in VARIANT_NAMES:
        variant_directory = output_directory / variant
        variant_directory.mkdir(parents=True, exist_ok=True)
        for source_path in images:
            with Image.open(source_path) as source:
                output = apply_variant(source, variant)
                if output.size != source.size:
                    raise ValueError(f"Variant changed image dimensions for {source_path.name}")
                dimensions[source_path.name] = [source.width, source.height]
                output.save(variant_directory / source_path.name, "JPEG", quality=95)

    manifest: dict[str, object] = {
        "input_directory": str(input_directory),
        "image_count": len(images),
        "variants": list(VARIANT_NAMES),
        "resize_policy": "No resize, crop, rotation, or upscale; every output preserves the prepared input dimensions.",
        "variant_definitions": {
            "baseline": "RGB copy",
            "autocontrast": "PIL autocontrast with cutoff=0",
            "contrast_1_3": "PIL RGB contrast enhancement factor=1.3",
        },
        "image_dimensions": dimensions,
    }
    output_directory.mkdir(parents=True, exist_ok=True)
    (output_directory / "manifest.json").write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    return manifest


def main() -> int:
    parser = argparse.ArgumentParser(description="Create controlled OCR preprocessing variants for offline A/B evaluation.")
    parser.add_argument("--input-dir", type=Path, default=GENERAL_BASELINE_ROOT / "data" / "images")
    parser.add_argument("--output-dir", type=Path, default=GENERAL_BASELINE_ROOT / "preprocessing_variants")
    args = parser.parse_args()
    manifest = create_variants(args.input_dir, args.output_dir)
    print(f"Prepared {manifest['image_count']} images for: {', '.join(manifest['variants'])}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
