$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$folder = Join-Path $PSScriptRoot '..\assets\matching_cartoon'
New-Item -ItemType Directory -Path $folder -Force | Out-Null
$ids = @(355399, 201984, 25185, 172482, 312931, 241793, 80, 206318, 211308, 74)
foreach ($id in $ids) {
    $path = Join-Path $folder "$id.png"
    if (-not (Test-Path -LiteralPath $path)) {
        Invoke-WebRequest -UseBasicParsing -Uri "https://openclipart.org/image/800px/$id" -OutFile $path
    }
    Write-Output "Siap: $id.png"
}
