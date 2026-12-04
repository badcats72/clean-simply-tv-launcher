# Setup guide for AI assistants

This is how the launcher was installed on the tested TV, written so that an AI assistant (Claude Code or similar, on a Windows PC) can do it for another user. Go step by step, explain each one in the user's language, and **ask before anything that changes the TV**.

## 0. Tools on the PC

- **ADB**: `adb version`. If it is missing, Google's *platform-tools* (official zip) is enough.
- **JDK 17+**: `javac -version` (or a JDK under `C:\Program Files\Java`). `scripts/build.ps1` finds it.
- **Android SDK** command-line tools in `%LOCALAPPDATA%\Android\Sdk` (or `ANDROID_HOME`), with:
  `sdkmanager "platforms;android-28" "build-tools;34.0.0"`.
  This needs the user to accept the **Android SDK license**: ask them first, do not accept it silently.

## 1. Connect to the TV

1. The user turns on network debugging: [ADB-NETWORK.md](ADB-NETWORK.md).
2. Find the TV: ask for its IP, or scan the local network for port 5555. A TV with debugging off shows no open port.
3. `adb connect <ip>:5555`. The first time, the TV asks **"Allow debugging?"**: tell the user to accept it on screen (with "always allow"), then wait for `adb devices` to show `device`.
4. Look at the TV: `getprop ro.product.manufacturer`, `ro.product.model`, `ro.build.version.release`, `ro.product.cpu.abi`, `wm size`, `wm density`. The launcher needs Android 7+ (API 24); it was made on Android 9, 1920x1080 at 320 dpi.

## 2. The TV's HDMI inputs

1. `adb shell dumpsys tv_input` lists the inputs. On MediaTek TVs:
   - ids look like `com.mediatek.tvinput/.hdmi.HDMIInputService/HW5`;
   - the `mHardwareInputIdMap` and `TvInputHardwareInfo {id=…, hdmi_port=…}` lines link each `HWn` to its HDMI port (tested TV: **HW4 = HDMI 1, HW5 = HDMI 2, HW6 = HDMI 3**).
2. The names the user gave to inputs in the TV menu: `adb shell settings get secure tv_input_custom_labels`.
   They may disagree with what the user tells you: **ask which device is on which port**, and trust a test on screen.
3. Test before writing anything: `adb shell am start -a android.intent.action.VIEW -d "content://android.media.tv/passthrough/<id, with / encoded as %2F>"`, then ask the user what the TV shows.
4. Other chips (Realtek, Amlogic…) use other ids: take them from `dumpsys tv_input`, and set `sources.package` to the package that owns the TV's real inputs.

## 3. Tiles, HDMI ports, language, city: on the TV

Since the Customize screen exists, the user can do this part with the remote (Right on the Settings tile): add or remove tiles, pick the HDMI port of each device from the TV's own list, choose the language, search the weather city. Walk them through it, or set good starting values in `config.properties` (`tiles=`, `tile.<id>.input=`, `language=`, `weather.*`) so the first screen is already right. Values set in Customize win over `config.properties`.

To find the coordinates of a city yourself (for `config.properties`):

Find the coordinates with Open-Meteo's geocoding (free, no key):
`https://geocoding-api.open-meteo.com/v1/search?name=<city>&count=1&language=en`.
Put `weather.city`, `weather.latitude`, `weather.longitude` in `config.properties`.

## 4. Build and install

1. `copy config.example.properties config.properties` and fill in the values from steps 2 and 3.
2. `.\scripts\build.ps1` → `build\TvHome.apk` (a local signing key `tvhome.keystore` is created the first time; keep it, never publish it).
3. `.\scripts\install.ps1 -Tv <ip>`: installs the APK, makes it the default home screen, turns on the remote key service. Run it again after every rebuild (an update can turn the key service off).
4. Take a screenshot to check: `adb shell screencap -p /sdcard/h.png` then `adb pull /sdcard/h.png`. Video and HDMI pictures come out black on screenshots: ask the user what they see.
5. SmartTube, if the user wants it: `.\scripts\install-smarttube.ps1 -Tv <ip>` (latest release from GitHub, universal APK). It updates itself afterwards.

## 5. Remote keys

The app keys of the remote (YouTube, Netflix, Prime Video, Mic…) are "global keys": the system sends them to the TV maker's dispatcher (`adb shell dumpsys window policy`, `mKeyMapping` section; on Vestel also `/system/etc/hot-key-info.ini`). The launcher's accessibility service sees them first and can replace them.

To find a key's code:
1. Set `debug.keys=true` in `config.properties`, rebuild, `install.ps1`.
2. Clear the log: `adb shell rm -f /sdcard/Android/data/com.perso.tvhome/files/keys.txt`.
3. Ask the user to press the key (tell them when, they have the remote), then read: `adb shell cat /sdcard/Android/data/com.perso.tvhome/files/keys.txt`.
4. Add `key.<code>=<action>`, set `debug.keys=false`, rebuild, reinstall.

`adb shell input keyevent …` does **not** go through accessibility services: only real key presses can be tested.
Codes on the tested Vestel remote: YouTube **247**, Netflix **265**, Prime Video **249**, Mic **225** (the Mic key is in fact the Bluetooth pairing key: voice only works once the remote is paired over Bluetooth).

## 6. Clean-up (optional, ask first)

1. `.\scripts\debloat.ps1 -Tv <ip> -List`: show the user what would be disabled and explain it (streaming apps, official YouTube, Google TV home and recommendations, maker's portal, Assistant and voice search).
2. Only with their yes: `.\scripts\debloat.ps1 -Tv <ip>`. Nothing is deleted.
3. Google Play services, the Google services framework and the built-in Chromecast (`com.google.android.apps.mediashell`) stay: casting still works.
4. Check the home screen is still ours: `cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME`.

## 7. Undo

`.\scripts\restore.ps1 -Tv <ip>` turns every disabled app back on, gives the Google TV home back and frees the remote keys. Add `-Uninstall` to remove the launcher.

## Things learned on the tested TV

- Android 9 refuses a `<gradient>` whose `angle` is not a multiple of 45: the drawable fails to load and the app crashes at start.
- Turning the TV "off" with the remote only suspends it; it wakes up briefly in the background for Android's scheduled alarms (screen off, USB ports powered). Not caused by the launcher.
- The Google account may ask for the password in a loop when Google Play services are years old. The Play Store is then unusable; install apps with ADB (official APKs from the developers' GitHub or website).
- Reinstalling the APK may clear `enabled_accessibility_services`: `install.ps1` sets it again.
