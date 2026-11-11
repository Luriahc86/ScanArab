[CmdletBinding()]
param([Parameter(Mandatory=$true)][ValidatePattern('^https://')][string]$ApiUrl)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dir = Join-Path $root '.release-signing'
$keystore = Join-Path $dir 'scanarab-release.jks'
$passwordPath = Join-Path $dir 'password.dpapi'
if (-not (Test-Path -LiteralPath $keystore) -or -not (Test-Path -LiteralPath $passwordPath)) {
    throw 'Kunci rilis belum tersedia. Jangan mengganti kunci aplikasi yang sudah diterbitkan.'
}
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr' }
if (-not $env:ANDROID_HOME) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$secure = (Get-Content -LiteralPath $passwordPath -Raw).Trim() | ConvertTo-SecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try {
    $password = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
    $env:SCANARAB_RELEASE_STORE_FILE = $keystore
    $env:SCANARAB_RELEASE_STORE_PASSWORD = $password
    $env:SCANARAB_RELEASE_KEY_PASSWORD = $password
    Push-Location $root
    try {
        & .\gradlew.bat --no-configuration-cache :app:assembleRelease "-PSCANARAB_API_URL=$ApiUrl"
        if ($LASTEXITCODE -ne 0) { throw 'Build rilis gagal.' }
    } finally { Pop-Location }
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    Remove-Item Env:SCANARAB_RELEASE_STORE_FILE,Env:SCANARAB_RELEASE_STORE_PASSWORD,Env:SCANARAB_RELEASE_KEY_PASSWORD -ErrorAction SilentlyContinue
    $password = $null
}
