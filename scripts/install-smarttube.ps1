# Télécharge la dernière version stable de SmartTube (GitHub yuliskov/SmartTube) et l'installe sur la TV.
#   .\scripts\install-smarttube.ps1 -Tv 192.168.1.50
# Version « universal » : fonctionne quel que soit le processeur de la TV.
param([Parameter(Mandatory = $true)][string]$Tv)
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
if ($Tv -notmatch ':') { $Tv = "${Tv}:5555" }

$rel = Invoke-RestMethod 'https://api.github.com/repos/yuliskov/SmartTube/releases/latest'
$asset = $rel.assets | Where-Object { $_.name -match 'universal\.apk$' } | Select-Object -First 1
if (-not $asset) { throw "APK universal introuvable dans la release $($rel.tag_name)" }

$dir = Join-Path $env:TEMP "smarttube-$($rel.tag_name)"
New-Item -ItemType Directory -Force $dir | Out-Null
$apk = Join-Path $dir $asset.name
Write-Host "SmartTube $($rel.tag_name) : $($asset.name)"
Invoke-WebRequest $asset.browser_download_url -OutFile $apk -UseBasicParsing

adb connect $Tv | Out-Host
adb -s $Tv install -r $apk | Out-Host
