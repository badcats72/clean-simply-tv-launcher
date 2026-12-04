# Clean & Simply TV Launcher: instructions for AI assistants

If a user sent you this repository and asked you to install it on their TV, follow **[docs/AI-SETUP.md](docs/AI-SETUP.md)** step by step. Network ADB, which the user turns on themselves with the remote, is explained in **[docs/ADB-NETWORK.md](docs/ADB-NETWORK.md)**.

Essential rules (details in AI-SETUP.md):

- Speak the user's language, simply; explain each step and ask before changing the TV.
- Only **disable** apps (`pm disable-user`), never uninstall system apps. Never disable Google Play services (`com.google.android.gms`, `com.google.android.gsf`) or the TV's own input/tuner packages. Show the `debloat.ps1 -List` output and get a yes first.
- Undo is always possible: `scripts/restore.ps1 -Tv <ip>`.
- Never flash firmware, never accept a TV system update for the user, never type passwords for them.
- `adb shell input keyevent` bypasses the accessibility service: test remote keys with the real remote, asking the user to press them.
- The project was tested on one TV (Continental / Vestel, Android 9, MediaTek): verify, do not assume.

Code layout: `src/` (Java, no Gradle), `res/` (layouts, vectors, `values` English + `values-fr` French), `scripts/` (PowerShell + ADB: build, install, debloat, restore, SmartTube), `config.example.properties` (per-TV settings; the user's own `config.properties` is git-ignored), `docs/`. Code comments are in French.
