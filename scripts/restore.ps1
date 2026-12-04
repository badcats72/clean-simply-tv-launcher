# Remet la TV dans son état d'origine : réactive les applis, l'accueil Google TV et les touches d'origine.
#   .\scripts\restore.ps1 -Tv 192.168.1.50
#   .\scripts\restore.ps1 -Tv 192.168.1.50 -Uninstall    désinstalle aussi le launcher
param([Parameter(Mandatory = $true)][string]$Tv, [switch]$Uninstall)
if ($Tv -notmatch ':') { $Tv = "${Tv}:5555" }

$packages = 'com.netflix.ninja', 'com.mstar.netflixobserver', 'com.amazon.amazonvideo.livingroom',
    'com.google.android.youtube.tv', 'com.google.android.youtube.tvmusic', 'com.google.android.videos',
    'com.google.android.play.games', 'com.vestel.tv.eib', 'com.google.android.leanbacklauncher.recommendations',
    'com.google.android.tvrecommendations', 'com.google.android.leanbacklauncher', 'com.google.android.tvlauncher',
    'com.android.vending', 'com.google.android.katniss', 'com.google.android.speech.pumpkin',
    'com.google.android.feedback', 'com.google.android.tv.bugreportsender', 'com.google.android.apps.nbu.smartconnect.tv'

adb connect $Tv | Out-Null
$all = adb -s $Tv shell pm list packages | ForEach-Object { $_ -replace '^package:', '' }
foreach ($p in $packages) { if ($all -contains $p) { adb -s $Tv shell pm enable $p | Out-Host } }

# Touches de la télécommande : comportement d'origine
adb -s $Tv shell settings delete secure enabled_accessibility_services
# Accueil Google TV
adb -s $Tv shell cmd package set-home-activity com.google.android.tvlauncher/.MainActivity
if ($Uninstall) { adb -s $Tv uninstall com.perso.tvhome }
