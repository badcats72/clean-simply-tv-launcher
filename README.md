# Clean & Simply TV Launcher

![Clean & Simply TV Launcher on a Continental (Vestel) Android TV](images/home.png)

A minimal, good-looking home screen for **Android TV**, made for people who mostly use their TV as a screen for **consoles** and a **PC**, plus a bit of YouTube.
No recommendations, no ads, no rows of apps you never open: the clock, the weather, a few big tiles, and that's it.

Made for **older, low-memory Android TVs**: it was built and tested on a **Continental** (Vestel-built) TV running **Android 9** with a MediaTek chip and only 1.3 GB of RAM, and every choice below takes that into account. Other **Vestel** TVs (Telefunken, Hitachi, Toshiba, JVC, Finlux, Polaroid…) and other MediaTek Android TVs should work too, with a few settings changed.

> [!IMPORTANT]
> **Built by an AI, meant to be installed with an AI.**
> This project was created by **Claude**, Anthropic's AI, which wrote all the code and scripts, assisted by a human who tested everything on the TV and guided the work.
> Setting it up takes many technical steps (ADB over the network, finding your TV's HDMI input ids, building the APK), so it is **mainly designed to be installed by an AI assistant such as Claude** (for example Claude Code on a Windows PC). **Just send it the link to this page** and ask it to install the launcher on your TV: the step-by-step instructions for the AI are in [`CLAUDE.md`](CLAUDE.md) and [`docs/AI-SETUP.md`](docs/AI-SETUP.md). You will only have to turn on network debugging on the TV ([how-to](docs/ADB-NETWORK.md)) and press a few buttons on the remote when asked.

| Sources panel | Apps grid | Customize (Right on Settings) |
|:---:|:---:|:---:|
| <a href="images/sources.png"><img src="images/sources.png" width="280" alt="Sources panel"></a> | <a href="images/apps.png"><img src="images/apps.png" width="280" alt="Apps grid"></a> | <a href="images/customize.png"><img src="images/customize.png" width="280" alt="Customize screen: tiles on the home screen"></a> |
| **HDMI port of a tile** | **Language** | **Minimal setup (5 tiles)** |
| <a href="images/hdmi-port.png"><img src="images/hdmi-port.png" width="280" alt="Choosing the HDMI input of a tile"></a> | <a href="images/language.png"><img src="images/language.png" width="280" alt="Choosing the language"></a> | <a href="images/home-minimal.png"><img src="images/home-minimal.png" width="280" alt="Minimal home screen: PC, PS5, SmartTube, Sources, Settings"></a> |

Real screenshots of the TV (1920x1080 interface). Input names picked in the TV's settings (Computer, Game console, Blu-ray player, DVD player, Set-top box) are shown in the launcher's language.

**The interface is available in English, French, German, Spanish, Portuguese, Italian, Dutch and Polish** (it follows the TV's language, or can be set in Customize).

## What it does

- **Home screen** replacing the Google TV one: big clock and date, **weather** of your city (Open-Meteo, free, no account) and **up to 7 tiles**, chosen by you and always in the same order: HDMI devices by port (HDMI 1, 2, 3…), then apps (YouTube, Twitch, other video apps…), then Sources and Settings, which are always there:

  | Kind | Tiles available | Action |
  |---|---|---|
  | Consoles and HDMI devices | PS5, PS4, PS3, Xbox Series X, Xbox Series S, Xbox One X, Xbox One S, Xbox One, Xbox 360, Switch 2, Switch, Retro, PC, TV box, HDMI | switches the TV straight to the HDMI input you picked for it |
  | Apps | SmartTube, Twitch, Netflix, Prime Video, Disney+, Spotify, Plex, Jellyfin, Kodi, VLC, Moonlight | opens the app (its TV banner is used as the picture) |
  | TV | TV (channels), Sources, Settings | live TV, a clean list of the TV's real inputs, Android TV settings |

  Default: PS5, PC, [SmartTube](https://github.com/yuliskov/SmartTube) (the open source YouTube app without ads), Sources, Settings.
- **Customize screen**, on the TV, with the remote: press **Right on the Settings tile** and the page slides in. Tiles (add or remove, pick the HDMI port of each device from the TV's own list), language, weather city (search by name) or no weather at all, navigation sounds on or off. Changes are saved at once; Left goes back home.
- **Navigation sounds**: a short tick when moving between tiles, a sound when a window opens (apps drawer, Sources, Customize, choice lists) and when it closes, one for Back and one when a setting is confirmed in Customize. They replace the TV's own clicks and can be turned off in Customize.
- **Apps bar** under the tiles: a grid of every installed app (with TV banners), for the day you need something else.
- **Remote keys reassigned** (accessibility service, no root):

  | Key | Stock | Now (default config) |
  |---|---|---|
  | YouTube | YouTube app | SmartTube |
  | Netflix | Netflix | first console tile |
  | Prime Video | Prime Video | PC tile |
  | Mic | Google Assistant | a 10-hour fireplace video in SmartTube 🔥 |

  Actions available: `smarttube`, `console`, `pc`, `tile:<id>`, `sources`, `apps`, `video`. Key codes are set in [`config.example.properties`](config.example.properties).
- **Clean-up script**: disables (never deletes) the preinstalled apps and the Google TV home with its recommendations, which frees around 200 MB of RAM on a 1.3 GB TV. Google Play services and the built-in **Chromecast** are kept.
- Everything can be undone: [`scripts/restore.ps1`](scripts/restore.ps1).

## Made for old Android TVs

Cheap and older Android TVs (Android 9, 1 to 2 GB of RAM, a slow chip, a firmware the maker no longer updates) struggle with the Google TV home and its rows of recommendations. This launcher was written for that kind of TV:

- **Tiny and native**: plain Android code, no Leanback library, no third-party library, no Gradle. The APK is under 250 KB.
- **Nothing running in the background** except the remote key service; the weather is fetched every 30 minutes, only while the home screen is shown, and kept in cache for an instant display.
- **Built once**: the home screen is laid out when it opens, then only redrawn after a change in Customize. The Customize screen is separate and is only loaded when you open it.
- **Vector pictures and a few small PNGs**, sized for the 1920x1080 interface that these TVs draw (even on a 4K panel).
- **Clean-up script** for the heavy preinstalled apps, Google TV home, Assistant and recommendations: about 200 MB of RAM freed on the tested TV.
- **Workarounds for Android 9 quirks**, learned on the real TV and kept in the code and the setup guide (gradients, global remote keys, accessibility service turned off by updates, old Google Play services…).

## Which TVs?

| | |
|---|---|
| **Tested** | Continental (Vestel), Android 9, MediaTek, 1.3 GB RAM, Vestel IR remote |
| **Should work** | Other Vestel-built Android TVs (Telefunken, Hitachi, Toshiba, JVC, Finlux, Polaroid…) and MediaTek Android TVs, Android 7 to 11: the setup guide shows the AI how to check the HDMI input ids and remote key codes of your TV |
| **Partly** | Other Android TV chips (Realtek, Amlogic…): the home screen, apps and weather work; HDMI tiles need that TV's own input ids, which the AI can find with the guide |
| **Not for** | Google TV (Android 12+, "Google TV" interface), Fire TV, non-Android smart TVs (webOS, Tizen) |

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

- **On the TV**: Right on the Settings tile opens the Customize screen (tiles and their HDMI ports, language, weather city). Nothing to rebuild.
- **Starting values** ([`config.example.properties`](config.example.properties)): default tiles and HDMI inputs, language, city, remote keys, fireplace video. Rebuild and reinstall after a change; what was set in Customize stays and wins.
- **Tile pictures**: `res/drawable-nodpi/img_ps5.png` and `img_pc.png` (transparent PNG, about 314 px wide), vector pictures in `res/drawable/art_*.xml` (the Xbox, Switch, TV and Twitch ones are simple placeholders). The catalogue of tiles is in [`TileType.java`](src/com/perso/tvhome/TileType.java).

## Known limits

- Built for **MediaTek** TVs: HDMI inputs are opened with `com.mediatek.tvinput/.hdmi.HDMIInputService/HWn` ids. Other chips use other ids, see the setup guide.
- `adb shell input keyevent` does **not** go through the accessibility service: remote key mapping can only be tested with the real remote.
- Reinstalling the APK can turn the remote key service off: `install.ps1` turns it back on.
- On this TV, the Google account and Play Store stopped working (Google Play services frozen at a 2023 version, sign-in loop). Unrelated to the launcher, but it means apps have to be installed with ADB.

## Credits

- Code and scripts: Claude (Anthropic), tested and guided by [badcats72](https://github.com/badcats72).
- Tile pictures (consoles, PC, TV box, TV): made or reworked with AI for this project.
- Navigation sounds: royalty-free sound effects.
- Icons: [Material Icons](https://fonts.google.com/icons) (Apache 2.0), redrawn as Android vectors.
- Weather: [Open-Meteo](https://open-meteo.com/) (CC BY 4.0).
- Third-party names and logos (PlayStation, YouTube, Netflix, Prime Video, SmartTube…) belong to their owners and are only used to describe what the launcher does.

## License

[MIT](LICENSE)
