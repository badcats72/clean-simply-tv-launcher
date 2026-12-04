# Désactive les applis inutiles (sans rien supprimer : réversible avec restore.ps1).
#   .\scripts\debloat.ps1 -Tv 192.168.1.50            liste par défaut
#   .\scripts\debloat.ps1 -Tv 192.168.1.50 -List      affiche ce qui serait désactivé, sans rien faire
# Les services Google Play (gms, gsf) et le Chromecast intégré (mediashell) sont gardés exprès.
param([Parameter(Mandatory = $true)][string]$Tv, [switch]$List)
if ($Tv -notmatch ':') { $Tv = "${Tv}:5555" }

$packages = @(
    # Applis de streaming préinstallées
    'com.netflix.ninja', 'com.mstar.netflixobserver', 'com.amazon.amazonvideo.livingroom',
    # YouTube officiel (remplacé par SmartTube) et applis Google inutiles
    'com.google.android.youtube.tv', 'com.google.android.youtube.tvmusic',
    'com.google.android.videos', 'com.google.android.play.games',
    # Accueil Google TV et ses recommandations (remplacés par ce launcher)
    'com.google.android.tvlauncher', 'com.google.android.leanbacklauncher',
    'com.google.android.leanbacklauncher.recommendations', 'com.google.android.tvrecommendations',
    # Portail du fabricant (Vestel)
    'com.vestel.tv.eib',
    # Assistant, recherche vocale, rapports
    'com.google.android.katniss', 'com.google.android.speech.pumpkin',
    'com.google.android.feedback', 'com.google.android.tv.bugreportsender',
    'com.google.android.apps.nbu.smartconnect.tv'
)

adb connect $Tv | Out-Null
$installed = adb -s $Tv shell pm list packages -e | ForEach-Object { $_ -replace '^package:', '' }
foreach ($p in $packages) {
    if ($installed -notcontains $p) { continue }
    if ($List) { Write-Host "à désactiver : $p"; continue }
    adb -s $Tv shell pm disable-user --user 0 $p | Out-Host
}
