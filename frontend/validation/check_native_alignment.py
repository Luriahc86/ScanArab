"""Read an Android APK and report 16 KB alignment of its 64-bit native libraries."""
import json
import struct
import sys
import zipfile
from pathlib import Path


def inspect(apk: Path):
    rows = []
    with zipfile.ZipFile(apk) as archive, apk.open("rb") as stream:
        for item in archive.infolist():
            if not item.filename.endswith(".so") or not any(
                item.filename.startswith(f"lib/{abi}/") for abi in ("arm64-v8a", "x86_64")
            ):
                continue
            data = archive.read(item)
            if data[:5] != b"\x7fELF\x02":
                raise ValueError(f"Not a 64-bit ELF: {item.filename}")
            order = "<" if data[5] == 1 else ">"
            phoff = struct.unpack_from(order + "Q", data, 32)[0]
            entry_size, count = struct.unpack_from(order + "HH", data, 54)
            alignments = []
            for index in range(count):
                position = phoff + index * entry_size
                if struct.unpack_from(order + "I", data, position)[0] == 1:
                    alignments.append(struct.unpack_from(order + "Q", data, position + 48)[0])
            stream.seek(item.header_offset + 26)
            name_length, extra_length = struct.unpack("<HH", stream.read(4))
            offset = item.header_offset + 30 + name_length + extra_length
            elf_ok = bool(alignments) and min(alignments) >= 16384
            zip_ok = item.compress_type != zipfile.ZIP_STORED or offset % 16384 == 0
            rows.append(dict(library=item.filename, load_alignments=alignments,
                             zip_data_offset=offset, elf_16kb=elf_ok, zip_16kb=zip_ok))
    return rows


if __name__ == "__main__":
    result = inspect(Path(sys.argv[1]))
    print(json.dumps(result, indent=2))
    sys.exit(0 if result and all(row["elf_16kb"] and row["zip_16kb"] for row in result) else 1)
