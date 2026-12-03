# Changelog

This changelog tracks the Android-only project. Older versioned release notes remain in [RELEASE_NOTES.md](RELEASE_NOTES.md).

## Unreleased

- Set this repository's project scope to Android, initially targeting the NVIDIA Shield Tablet and other compatible 32-bit ARM devices.
- Added an SDL3 Android app for API 24+ and discovery of player-owned PC Special Edition game data in `/sdcard/nfsse` or a mounted storage volume; files are verified and read in place, and no EA game data is bundled.
- Added a GitHub Actions build for the `armeabi-v7a` debug APK and an artifact download path.
- Replaced the Android folder picker with direct reads from a verified `nfsse` directory on shared storage, requesting read permission when needed and also checking mounted removable storage. Android does not copy or modify the source data. Android text input is now requested for name entry instead of at app startup. Android system Back is forwarded to SDL as Escape, gamepad Back maps to Escape for race-menu navigation, and Gamepad Start pauses a race; device retesting is pending.
- Routed Android controller Back/Select key events through the same SDL Escape path as system Back. Escape opens the in-race menu directly during a running race; when already paused, it exits the pause and opens the menu. Physical Shield Gamepad retesting is pending.
- Changed the Android activity launch mode after Shield logcat showed DocumentsUI opening as a new task and cancelling the picker result. The APK from Actions run 47204536418 includes this change.
- Added SDL video-driver/renderer identification to the game log for on-device acceleration diagnosis. A user reports Restomod '26 at roughly 3 FPS, but this is unmeasured; no graphics quality or resolution changes have been made.
- The earlier APK was verified in [GitHub Actions](https://github.com/dleer/spirited-drive/actions/runs/47156189385). The owner reports that a prior folder-imported build ran with game data and basic Shield Gamepad controls; the current direct-read path, Start/Back, and name entry still need retesting on the updated APK. The reported Restomod '26 slowdown has not been measured.
