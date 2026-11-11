[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$dir = Join-Path $root '.release-signing'
$keystore = Join-Path $dir 'scanarab-release.jks'
$encryptedPassword = Join-Path $dir 'password.dpapi'
if ((Test-Path -LiteralPath $keystore) -or (Test-Path -LiteralPath $encryptedPassword)) {
    throw 'Kunci atau password rilis sudah ada. Tidak akan ditimpa.'
}
$java = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { 'C:\Program Files\Android\Android Studio\jbr' }
$keytool = Join-Path $java 'bin\keytool.exe'
if (-not (Test-Path -LiteralPath $keytool)) { throw 'Java keytool tidak ditemukan.' }
New-Item -ItemType Directory -Path $dir -Force | Out-Null
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
$password = [Convert]::ToBase64String($bytes)
$secure = ConvertTo-SecureString $password -AsPlainText -Force
$env:SCANARAB_RELEASE_KEYGEN_PASSWORD = $password
try {
    & $keytool -genkeypair -alias scanarab -keyalg RSA -keysize 3072 -validity 10000 `
        -storetype PKCS12 -keystore $keystore -storepass:env SCANARAB_RELEASE_KEYGEN_PASSWORD `
        -keypass:env SCANARAB_RELEASE_KEYGEN_PASSWORD -dname 'CN=ScanArab, OU=ScanArab, O=ScanArab, C=ID'
    if ($LASTEXITCODE -ne 0) { throw 'Pembuatan keystore gagal; periksa folder kunci sebelum mencoba lagi.' }
    ConvertFrom-SecureString $secure | Set-Content -LiteralPath $encryptedPassword -Encoding ASCII
} finally {
    Remove-Item Env:SCANARAB_RELEASE_KEYGEN_PASSWORD -ErrorAction SilentlyContinue
    $password = $null
    [Array]::Clear($bytes, 0, $bytes.Length)
}
Write-Host "Keystore rilis dibuat di $dir. Simpan cadangan keystore dan password dengan aman."
Write-Host 'Password terenkripsi hanya dapat dibuka oleh akun Windows ini; buat backup terpisah sebelum pindah komputer.'
