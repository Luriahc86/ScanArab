#!/usr/bin/env sh
set -eu

service_root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
python="$service_root/.venv/bin/python"

if [ ! -x "$python" ]; then
  python=python3
fi

cd "$service_root"
exec "$python" -m uvicorn main:app --host 127.0.0.1 --port 8002
