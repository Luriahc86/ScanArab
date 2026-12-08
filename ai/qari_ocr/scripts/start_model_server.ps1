[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$EnvFile = Join-Path $ProjectRoot '.env'
if (Test-Path -LiteralPath $EnvFile) {
    Get-Content -LiteralPath $EnvFile | ForEach-Object {
        if ($_ -match '^\s*([^#=\s]+)\s*=\s*(.*?)\s*$') { Set-Item -Path "Env:$($matches[1])" -Value $matches[2] }
    }
}
if (-not $env:LLAMA_SERVER_BIN) { throw 'LLAMA_SERVER_BIN is required. Set it in .env to your llama-server executable.' }
if (-not (Get-Command $env:LLAMA_SERVER_BIN -ErrorAction SilentlyContinue)) { throw "llama-server was not found: $env:LLAMA_SERVER_BIN" }
if (-not $env:QARI_MODEL_PATH) { $env:QARI_MODEL_PATH = 'models/Qwen3-VL-4B-Instruct.Q4_K_M.gguf' }
if (-not $env:QARI_MMPROJ_PATH) { $env:QARI_MMPROJ_PATH = 'models/Qwen3-VL-4B-Instruct.F16-mmproj.gguf' }
if (-not $env:QARI_GPU_LAYERS) { $env:QARI_GPU_LAYERS = '99' }
if (-not $env:QARI_CONTEXT_SIZE) { $env:QARI_CONTEXT_SIZE = '4096' }
if (-not $env:QARI_THREADS) { $env:QARI_THREADS = '4' }
if (-not $env:QARI_THREADS_BATCH) { $env:QARI_THREADS_BATCH = '4' }
if (-not $env:QARI_PARALLEL) { $env:QARI_PARALLEL = '1' }
if (-not $env:QARI_MMPROJ_OFFLOAD) { $env:QARI_MMPROJ_OFFLOAD = 'false' }
$ModelPath = if ([System.IO.Path]::IsPathRooted($env:QARI_MODEL_PATH)) { $env:QARI_MODEL_PATH } else { Join-Path $ProjectRoot $env:QARI_MODEL_PATH }
$MmprojPath = if ([System.IO.Path]::IsPathRooted($env:QARI_MMPROJ_PATH)) { $env:QARI_MMPROJ_PATH } else { Join-Path $ProjectRoot $env:QARI_MMPROJ_PATH }
if (-not (Test-Path -LiteralPath $ModelPath)) { throw 'QARI model is missing. Copy it manually to models/ or set QARI_MODEL_PATH.' }
if (-not (Test-Path -LiteralPath $MmprojPath)) { throw 'QARI mmproj is missing. Copy it manually to models/ or set QARI_MMPROJ_PATH.' }

Set-Location $ProjectRoot
$Arguments = @('-m', $ModelPath, '--mmproj', $MmprojPath, '-ngl', $env:QARI_GPU_LAYERS, '-c', $env:QARI_CONTEXT_SIZE, '-t', $env:QARI_THREADS, '-tb', $env:QARI_THREADS_BATCH, '--parallel', $env:QARI_PARALLEL, '--host', '127.0.0.1', '--port', '8081')
if ($env:QARI_MMPROJ_OFFLOAD -ne 'true') { $Arguments += '--no-mmproj-offload' }
& $env:LLAMA_SERVER_BIN @Arguments
