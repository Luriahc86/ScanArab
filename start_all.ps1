[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$qariRoot = Join-Path $projectRoot 'ai\qari_ocr'
$nllbRoot = Join-Path $projectRoot 'ai\nllb_translation'
$backendRoot = Join-Path $projectRoot 'backend'
$composeFile = Join-Path $backendRoot 'docker-compose.yml'
$backendPython = Join-Path $backendRoot '.venv\Scripts\python.exe'
$shellExe = if ($PSVersionTable.PSEdition -eq 'Core') {
    Join-Path $PSHOME 'pwsh.exe'
} else {
    Join-Path $PSHOME 'powershell.exe'
}

function Quote-ForPowerShell([string]$value) {
    return "'" + $value.Replace("'", "''") + "'"
}

$services = @(
    [pscustomobject]@{
        Name = 'QARI model (8081)'
        Port = 8081
        Directory = $qariRoot
        Script = Join-Path $qariRoot 'scripts\start_model_server.ps1'
        Command = $null
    }
    [pscustomobject]@{
        Name = 'QARI API (8000)'
        Port = 8000
        Directory = $qariRoot
        Script = Join-Path $qariRoot 'scripts\start_api.ps1'
        Command = $null
    }
    [pscustomobject]@{
        Name = 'NLLB API (8002)'
        Port = 8002
        Directory = $nllbRoot
        Script = Join-Path $nllbRoot 'scripts\start_api.ps1'
        Command = $null
    }
    [pscustomobject]@{
        Name = 'Backend (8001)'
        Port = 8001
        Directory = $backendRoot
        Script = $null
        Command = "& $(Quote-ForPowerShell $backendPython) -m uvicorn app.main:app --host 0.0.0.0 --port 8001"
    }
)

foreach ($service in $services) {
    if ($service.Script -and -not (Test-Path -LiteralPath $service.Script -PathType Leaf)) {
        throw "Startup script not found: $($service.Script)"
    }
}
if (-not (Test-Path -LiteralPath $backendPython -PathType Leaf)) {
    throw "Backend Python not found: $backendPython. Create backend/.venv and install requirements first."
}
if (-not (Test-Path -LiteralPath $composeFile -PathType Leaf)) {
    throw "Docker Compose file not found: $composeFile"
}
if (-not (Test-Path -LiteralPath $shellExe -PathType Leaf)) {
    throw "PowerShell executable not found: $shellExe"
}
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw 'Docker CLI not found. Install or start Docker Desktop before running this script.'
}

Write-Host 'Starting PostgreSQL with Docker Compose...'
& docker compose --project-directory $backendRoot -f $composeFile up -d db
if ($LASTEXITCODE -ne 0) {
    throw 'Could not start PostgreSQL. Check that Docker Desktop is running.'
}

$databaseContainer = & docker compose --project-directory $backendRoot -f $composeFile ps -q db
if ($LASTEXITCODE -ne 0 -or -not $databaseContainer) {
    throw 'Could not find the PostgreSQL container after starting it.'
}

$databaseReady = $false
for ($attempt = 0; $attempt -lt 60; $attempt++) {
    $health = & docker inspect --format '{{.State.Health.Status}}' $databaseContainer
    if ($LASTEXITCODE -ne 0) {
        throw 'Could not read PostgreSQL container health.'
    }
    if ($health -eq 'healthy') {
        $databaseReady = $true
        break
    }
    if ($health -eq 'unhealthy') {
        throw 'PostgreSQL is unhealthy. Check: docker compose -f backend/docker-compose.yml logs db'
    }
    Start-Sleep -Seconds 2
}
if (-not $databaseReady) {
    throw 'PostgreSQL did not become healthy within 120 seconds.'
}
Write-Host 'PostgreSQL is ready.'

foreach ($service in $services) {
    $listeners = @(Get-NetTCPConnection -State Listen -LocalPort $service.Port -ErrorAction SilentlyContinue)
    if ($listeners.Count -gt 0) {
        $processIds = ($listeners.OwningProcess | Sort-Object -Unique) -join ', '
        Write-Host "Port $($service.Port) already has a listener (PID $processIds); skipping $($service.Name)."
        continue
    }
    $runCommand = if ($service.Script) {
        "& $(Quote-ForPowerShell $service.Script)"
    } else {
        $service.Command
    }
    $command = "Set-Location -LiteralPath $(Quote-ForPowerShell $service.Directory); " +
        "`$Host.UI.RawUI.WindowTitle = $(Quote-ForPowerShell $service.Name); $runCommand"
    $encodedCommand = [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($command))
    Start-Process -FilePath $shellExe -WorkingDirectory $service.Directory -ArgumentList @(
        '-NoExit', '-NoProfile', '-ExecutionPolicy', 'Bypass', '-EncodedCommand', $encodedCommand
    ) | Out-Null
    Write-Host "Started $($service.Name) in a new PowerShell window."
}

Write-Host 'Backend docs: http://127.0.0.1:8001/docs'
Write-Host 'Android via LAN: use this computer LAN IP with port 8001 in the APK build.'
Write-Host 'Close newly opened windows to stop their services. Existing processes and PostgreSQL keep running.'
