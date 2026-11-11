[CmdletBinding()]
param([switch]$CheckOnly)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$backend = Join-Path $root 'backend'
$dockerExe = Join-Path $env:LOCALAPPDATA 'Programs\DockerDesktop\Docker Desktop.exe'
$shell = Join-Path $PSHOME 'powershell.exe'
if (-not (Test-Path -LiteralPath $shell)) { $shell = (Get-Command powershell.exe).Source }
$logs = Join-Path $backend 'logs\server'
$env:PUBLIC_SERVER_MODE = 'true'
$env:PUBLIC_BASE_URL = 'https://komptinggi3.tailf3e842.ts.net'
$env:LOG_FILE = 'logs/public_app.log'

$services = @(
    @{Name='qari-model'; Port=8081; Dir=(Join-Path $root 'ai\qari_ocr'); Script='scripts\start_model_server.ps1'},
    @{Name='qari-api'; Port=8000; Dir=(Join-Path $root 'ai\qari_ocr'); Script='scripts\start_api.ps1'},
    @{Name='nllb'; Port=8002; Dir=(Join-Path $root 'ai\nllb_translation'); Script='scripts\start_api.ps1'},
    @{Name='backend'; Port=8011; Dir=$backend; Script=$null}
)
foreach ($item in $services) {
    if ($item.Script -and -not (Test-Path -LiteralPath (Join-Path $item.Dir $item.Script))) {
        throw "Skrip $($item.Name) tidak ditemukan."
    }
}
if (-not (Test-Path -LiteralPath (Join-Path $backend '.venv\Scripts\python.exe'))) { throw 'Python backend tidak ditemukan.' }
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) { throw 'Docker tidak ditemukan.' }
if ($CheckOnly) {
    Write-Output 'Konfigurasi supervisor valid; tidak ada layanan yang diubah.'
    exit 0
}

$newMutex = $false
$mutex = New-Object System.Threading.Mutex($true, 'Local\ScanArabServerSupervisor', [ref]$newMutex)
if (-not $newMutex) { Write-Output 'Supervisor sudah berjalan.'; exit 0 }
New-Item -ItemType Directory -Path $logs -Force | Out-Null
function Log([string]$message) { Add-Content -LiteralPath (Join-Path $logs 'supervisor.log') -Value "$(Get-Date -Format s) $message" }
function PortOpen([int]$port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $pending = $client.BeginConnect('127.0.0.1', $port, $null, $null)
        if (-not $pending.AsyncWaitHandle.WaitOne(700)) { return $false }
        $client.EndConnect($pending)
        return $true
    } catch { return $false } finally { $client.Close() }
}
function DockerReady {
    $old = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        & docker info --format '{{.ServerVersion}}' 2>$null | Out-Null
        return ($LASTEXITCODE -eq 0)
    } finally { $ErrorActionPreference = $old }
}
function QuoteArgument([string]$s) { return '"' + $s.Replace('"', '\"') + '"' }

$children = @{}
$dockerStarted = $false
try {
    Log 'Supervisor aktif.'
    while ($true) {
        try {
            if (-not (DockerReady)) {
                $desktopProcess = Get-Process -Name 'Docker Desktop' -ErrorAction SilentlyContinue
                if ((-not $dockerStarted -or -not $desktopProcess) -and (Test-Path -LiteralPath $dockerExe)) {
                    Start-Process -FilePath $dockerExe -WindowStyle Hidden | Out-Null
                    $dockerStarted = $true
                    Log 'Docker Desktop sedang dimulai.'
                }
                Start-Sleep -Seconds 15
                continue
            }
            $dockerStarted = $false
            $old = $ErrorActionPreference
            try {
                $ErrorActionPreference = 'Continue'
                $dbState = & docker inspect --format '{{.State.Health.Status}}' mufradatar_db 2>$null
                $dbExists = $LASTEXITCODE -eq 0
                if (-not $dbExists -or $dbState -ne 'healthy') {
                    & docker compose --project-directory $backend -f (Join-Path $backend 'docker-compose.yml') up -d db 2>$null | Out-Null
                    Log 'Menunggu PostgreSQL siap.'
                    Start-Sleep -Seconds 15
                    continue
                }
            } finally { $ErrorActionPreference = $old }
            foreach ($item in $services) {
                $process = $children[$item.Name]
                if (PortOpen $item.Port) { continue }
                if ($process -and -not $process.HasExited) { continue }
                if ($item.Script) {
                    $exe = $shell
                    $args = @('-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', (QuoteArgument (Join-Path $item.Dir $item.Script)))
                } else {
                    $exe = Join-Path $backend '.venv\Scripts\python.exe'
                    $args = @('-m', 'uvicorn', 'app.main:app', '--host', '127.0.0.1', '--port', '8011', '--proxy-headers', '--forwarded-allow-ips', '127.0.0.1')
                }
                $children[$item.Name] = Start-Process -FilePath $exe -WorkingDirectory $item.Dir -ArgumentList $args -WindowStyle Hidden -PassThru `
                    -RedirectStandardOutput (Join-Path $logs "$($item.Name).out.log") `
                    -RedirectStandardError (Join-Path $logs "$($item.Name).err.log")
                Log "Menjalankan $($item.Name)."
            }
        } catch { Log "Kesalahan supervisor: $($_.Exception.Message)" }
        Start-Sleep -Seconds 20
    }
} finally {
    Log 'Supervisor berhenti.'
    $mutex.ReleaseMutex()
    $mutex.Dispose()
}
