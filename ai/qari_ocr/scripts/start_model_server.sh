#!/usr/bin/env sh
set -eu
PROJECT_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
[ -f "$PROJECT_ROOT/.env" ] && set -a && . "$PROJECT_ROOT/.env" && set +a
: "${LLAMA_SERVER_BIN:?Set LLAMA_SERVER_BIN in .env to llama-server}"
: "${QARI_MODEL_PATH:=models/Qwen3-VL-4B-Instruct.Q4_K_M.gguf}"
: "${QARI_MMPROJ_PATH:=models/Qwen3-VL-4B-Instruct.F16-mmproj.gguf}"
: "${QARI_GPU_LAYERS:=99}"
: "${QARI_THREADS:=4}"
: "${QARI_THREADS_BATCH:=4}"
: "${QARI_PARALLEL:=1}"
: "${QARI_MMPROJ_OFFLOAD:=false}"
[ -x "$LLAMA_SERVER_BIN" ] || { echo "llama-server not found: $LLAMA_SERVER_BIN" >&2; exit 1; }
case "$QARI_MODEL_PATH" in /*) MODEL_PATH="$QARI_MODEL_PATH";; *) MODEL_PATH="$PROJECT_ROOT/$QARI_MODEL_PATH";; esac
case "$QARI_MMPROJ_PATH" in /*) MMPROJ_PATH="$QARI_MMPROJ_PATH";; *) MMPROJ_PATH="$PROJECT_ROOT/$QARI_MMPROJ_PATH";; esac
[ -f "$MODEL_PATH" ] || { echo "QARI model missing; copy it manually or set QARI_MODEL_PATH." >&2; exit 1; }
[ -f "$MMPROJ_PATH" ] || { echo "QARI mmproj missing; copy it manually or set QARI_MMPROJ_PATH." >&2; exit 1; }
cd "$PROJECT_ROOT"
set -- -m "$MODEL_PATH" --mmproj "$MMPROJ_PATH" -ngl "$QARI_GPU_LAYERS" -t "$QARI_THREADS" -tb "$QARI_THREADS_BATCH" --parallel "$QARI_PARALLEL" --host 127.0.0.1 --port 8081
[ "$QARI_MMPROJ_OFFLOAD" = true ] || set -- "$@" --no-mmproj-offload
exec "$LLAMA_SERVER_BIN" "$@"
