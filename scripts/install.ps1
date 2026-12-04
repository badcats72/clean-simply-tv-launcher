# Installe le launcher sur la TV et en fait l'écran d'accueil.
#   .\scripts\install.ps1 -Tv 192.168.1.50
# Le débogage réseau doit être activé sur la TV (voir docs/ADB-NETWORK.md).
# À relancer après chaque recompilation : une mise à jour peut désactiver le service des touches.
param([Parameter(Mandatory = $true)][string]$Tv)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$apk = "$root\build\TvHome.apk"
if (-not (Test-Path $apk)) { throw "APK absent : lancez d'abord .\scripts\build.ps1" }
if ($Tv -notmatch ':') { $Tv = "${Tv}:5555" }

adb connect $Tv | Out-Host
if ((adb -s $Tv get-state 2>$null) -ne 'device') { throw "TV non autorisée : acceptez le message « Autoriser le débogage » sur la TV, puis relancez." }

adb -s $Tv install -r $apk | Out-Host

# Écran d'accueil par défaut
adb -s $Tv shell cmd package set-home-activity com.perso.tvhome/.HomeActivity | Out-Host

# Service d'accessibilité : touches d'applis de la télécommande (voir config.properties)
adb -s $Tv shell settings put secure enabled_accessibility_services com.perso.tvhome/com.perso.tvhome.KeyService
adb -s $Tv shell settings put secure accessibility_enabled 1

adb -s $Tv shell input keyevent KEYCODE_HOME
Write-Host "Accueil : $(adb -s $Tv shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME | Select-Object -Last 1)"
Write-Host "Touches : $(adb -s $Tv shell settings get secure enabled_accessibility_services)"
