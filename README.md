# Clean & Simply TV Launcher

![Clean & Simply TV Launcher on a Continental (Vestel) Android TV](images/home.png)

A minimal, good-looking home screen for **Android TV**, made for people who mostly use their TV as a screen for a **console** and a **PC**, plus a bit of YouTube.
No recommendations, no ads, no rows of apps you never open: the clock, the weather, five big tiles, and that's it.

Made on a **Continental** (Vestel-built) Android TV 9 with a MediaTek chip. Other **Vestel** TVs (Telefunken, Hitachi, Toshiba, JVC, Finlux, Polaroid…) and other MediaTek Android TVs should work too, with a few settings changed.

> [!IMPORTANT]
> **Built by an AI, meant to be installed with an AI.**
> This project was created by **Claude**, Anthropic's AI, which wrote all the code and scripts, assisted by a human who tested everything on the TV and guided the work.
> Setting it up takes many technical steps (ADB over the network, finding your TV's HDMI input ids, building the APK), so it is **mainly designed to be installed by an AI assistant such as Claude** (for example Claude Code on a Windows PC). **Just send it the link to this page** and ask it to install the launcher on your TV: the step-by-step instructions for the AI are in [`CLAUDE.md`](CLAUDE.md) and [`docs/AI-SETUP.md`](docs/AI-SETUP.md). You will only have to turn on network debugging on the TV ([how-to](docs/ADB-NETWORK.md)) and press a few buttons on the remote when asked.

| Sources panel | Apps grid |
|---|---|
| <a href="images/sources.png"><img src="images/sources.png" width="420" alt="Sources panel"></a> | <a href="images/apps.png"><img src="images/apps.png" width="420" alt="Apps grid"></a> |

Real screenshots of the TV (1920x1080 interface). The interface follows the TV's language: **English** or **French** (shown here).

## What it does

- **Home screen** replacing the Google TV one: big clock and date, **weather** of your city (Open-Meteo, free, no account), five tiles:

  | Tile | Action |
  |---|---|
  | Console (PS5 in the screenshots) | switches the TV straight to its HDMI input |
  | PC | switches the TV straight to its HDMI input |
  | SmartTube | opens [SmartTube](https://github.com/yuliskov/SmartTube), the open source YouTube app without ads |
  | Sources | a clean list of the TV's real inputs (HDMI, tuner) |
  | Settings | Android TV settings |

- **Apps bar** under the tiles: a grid of every installed app (with TV banners), for the day you need something else.
- **Remote keys reassigned** (accessibility service, no root):

  | Key | Stock | Now (default config) |
  |---|---|---|
  | YouTube | YouTube app | SmartTube |
  | Netflix | Netflix | console HDMI input |
  | Prime Video | Prime Video | PC HDMI input |
  | Mic | Google Assistant | a 10-hour fireplace video in SmartTube 🔥 |

  Actions available: `smarttube`, `console`, `pc`, `sources`, `apps`, `video`. Key codes are set in [`config.example.properties`](config.example.properties).
- **Clean-up script**: disables (never deletes) the preinstalled apps and the Google TV home with its recommendations, which frees around 200 MB of RAM on a 1.3 GB TV. Google Play services and the built-in **Chromecast** are kept.
- Everything can be undone: [`scripts/restore.ps1`](scripts/restore.ps1).

## Tested TV

| TV | Android | Chip | RAM | Interface | Remote |
|---|---|---|---|---|---|
| Continental (Vestel), 4K | 9 (API 28) | MediaTek (armeabi-v7a) | 1.3 GB | 1920x1080, 320 dpi | Vestel IR remote with YouTube, Netflix, Prime Video and Mic keys |

Other TVs are not tested. If you try one, please [open an issue](../../issues) with your TV model and what works or not.

## Requirements

- A Windows PC on the same network as the TV, with **ADB**, a **JDK 17+** and the **Android SDK** command-line tools (build-tools 34.0.0, platform android-28). No Android Studio, no Gradle.
- **Network debugging** turned on on the TV ([how-to](docs/ADB-NETWORK.md)).

## Quick start (if you do it yourself)

```powershell
# 1. Your TV's settings: city, HDMI inputs, remote keys
copy config.example.properties config.properties   # then edit it
# 2. Build the APK
.\scripts\build.ps1
# 3. Install it as the home screen (+ remote keys service)
.\scripts\install.ps1 -Tv 192.168.1.50
# 4. Optional: SmartTube, then the clean-up (look at the list first)
.\scripts\install-smarttube.ps1 -Tv 192.168.1.50
.\scripts\debloat.ps1 -Tv 192.168.1.50 -List
.\scripts\debloat.ps1 -Tv 192.168.1.50
```

Finding the right HDMI input ids and remote key codes for your TV is explained in [`docs/AI-SETUP.md`](docs/AI-SETUP.md).

## Undo

```powershell
.\scripts\restore.ps1 -Tv 192.168.1.50              # apps, Google TV home and remote keys back to stock
.\scripts\restore.ps1 -Tv 192.168.1.50 -Uninstall   # and remove the launcher
```

## Customising

- **Settings** ([`config.example.properties`](config.example.properties)): city and coordinates, tile labels and HDMI inputs, remote keys, fireplace video. Rebuild and reinstall after a change.
- **Tile pictures**: `res/drawable-nodpi/img_ps5.png` and `img_pc.png` (transparent PNG, about 314 px wide). Vector versions are in `res/drawable/art_*.xml`.

## Known limits

- Built for **MediaTek** TVs: HDMI inputs are opened with `com.mediatek.tvinput/.hdmi.HDMIInputService/HWn` ids. Other chips use other ids, see the setup guide.
- `adb shell input keyevent` does **not** go through the accessibility service: remote key mapping can only be tested with the real remote.
- Reinstalling the APK can turn the remote key service off: `install.ps1` turns it back on.
- On this TV, the Google account and Play Store stopped working (Google Play services frozen at a 2023 version, sign-in loop). Unrelated to the launcher, but it means apps have to be installed with ADB.

## Credits

- Code and scripts: Claude (Anthropic), tested and guided by [badcats72](https://github.com/badcats72).
- Console and PC pictures: AI-generated for this project.
- Icons: [Material Icons](https://fonts.google.com/icons) (Apache 2.0), redrawn as Android vectors.
- Weather: [Open-Meteo](https://open-meteo.com/) (CC BY 4.0).
- Third-party names and logos (PlayStation, YouTube, Netflix, Prime Video, SmartTube…) belong to their owners and are only used to describe what the launcher does.

## License

[MIT](LICENSE)
