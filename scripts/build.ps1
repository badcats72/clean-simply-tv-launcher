# Compile le launcher sans Gradle : aapt2 -> javac -> d8 -> zipalign -> apksigner
# Besoins : JDK 17+ et Android SDK (build-tools 34.0.0, platform android-28). Voir docs/AI-SETUP.md.
#   .\scripts\build.ps1               utilise config.properties (créé depuis config.example.properties s'il manque)
#   .\scripts\build.ps1 -Config autre.properties
param([string]$Config = '')
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "$env:LOCALAPPDATA\Android\Sdk" }
$bt = "$sdk\build-tools\34.0.0"
$jar = "$sdk\platforms\android-28\android.jar"
if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME\bin\javac.exe")) {
    $found = Get-ChildItem 'C:\Program Files\Java', 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Microsoft' -Directory -Filter 'jdk*' -ErrorAction SilentlyContinue |
        Where-Object { Test-Path "$($_.FullName)\bin\javac.exe" } | Select-Object -First 1
    if (-not $found) { throw 'JDK introuvable : installez un JDK 17+ ou définissez JAVA_HOME' }
    $env:JAVA_HOME = $found.FullName
}
$jdk = "$env:JAVA_HOME\bin"
$out = "$root\build"

# Réglages de la TV
if (-not $Config) {
    $Config = "$root\config.properties"
    if (-not (Test-Path $Config)) {
        Copy-Item "$root\config.example.properties" $Config
        Write-Host "config.properties créé depuis config.example.properties : adaptez-le à votre TV"
    }
}

if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force "$out\gen", "$out\classes", "$out\dex", "$out\assets" | Out-Null
Copy-Item $Config "$out\assets\config.properties"

& "$bt\aapt2.exe" compile --dir "$root\res" -o "$out\res.zip"
if ($LASTEXITCODE) { throw 'aapt2 compile' }
& "$bt\aapt2.exe" link -I $jar --manifest "$root\AndroidManifest.xml" --min-sdk-version 24 --target-sdk-version 28 `
    -A "$out\assets" --java "$out\gen" -o "$out\unsigned.apk" "$out\res.zip"
if ($LASTEXITCODE) { throw 'aapt2 link' }

$srcs = Get-ChildItem -Recurse "$root\src", "$out\gen" -Filter *.java | ForEach-Object FullName
& "$jdk\javac.exe" -encoding UTF-8 -source 8 -target 8 -nowarn -classpath $jar -d "$out\classes" @srcs
if ($LASTEXITCODE) { throw 'javac' }

$classes = Get-ChildItem -Recurse "$out\classes" -Filter *.class | ForEach-Object FullName
& "$bt\d8.bat" --release --min-api 24 --lib $jar --output "$out\dex" @classes
if ($LASTEXITCODE) { throw 'd8' }

Push-Location "$out\dex"
& "$jdk\jar.exe" uf "$out\unsigned.apk" classes.dex
Pop-Location
if ($LASTEXITCODE) { throw 'jar' }

& "$bt\zipalign.exe" -p -f 4 "$out\unsigned.apk" "$out\aligned.apk"
if ($LASTEXITCODE) { throw 'zipalign' }

# Clé de signature locale, créée au premier build (ne pas la publier : .gitignore)
$ks = "$root\tvhome.keystore"
if (-not (Test-Path $ks)) {
    & "$jdk\keytool.exe" -genkeypair -keystore $ks -alias tvhome -keyalg RSA -keysize 2048 -validity 10000 `
        -storepass tvhome -keypass tvhome -dname 'CN=TvHome'
}
& "$bt\apksigner.bat" sign --ks $ks --ks-pass pass:tvhome --key-pass pass:tvhome --out "$out\TvHome.apk" "$out\aligned.apk"
if ($LASTEXITCODE) { throw 'apksigner' }

Write-Host "OK -> $out\TvHome.apk"
