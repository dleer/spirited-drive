# Changelog

This changelog tracks the Android-only project. Older versioned release notes remain in [RELEASE_NOTES.md](RELEASE_NOTES.md).

## Unreleased

- Set this repository's project scope to Android, initially targeting the NVIDIA Shield Tablet and other compatible 32-bit ARM devices.
- Added an SDL3 Android app for API 24+ and a first-run folder import for player-owned PC Special Edition game data; no EA game data is bundled.
- Added a GitHub Actions build for the `armeabi-v7a` debug APK and an artifact download path.
- Removed Android single-ISO import; folder import is the supported Android path, while desktop ISO import remains available. Android text input is now requested for name entry instead of at app startup. Android system Back is forwarded to SDL as Escape, gamepad Back maps to Escape for race-menu navigation, and Gamepad Start pauses a race; device retesting is pending.
- Changed the Android activity launch mode after Shield logcat showed DocumentsUI opening as a new task and cancelling the picker result. The APK from Actions run 47204536418 includes this change.
- Added SDL video-driver/renderer identification to the game log for on-device acceleration diagnosis. A user reports Restomod '26 at roughly 3 FPS, but this is unmeasured; no graphics quality or resolution changes have been made.
- The earlier APK was verified in [GitHub Actions](https://github.com/dleer/spirited-drive/actions/runs/47156189385). The owner reports folder-imported data and basic Shield Gamepad controls work on the tablet; Start/Back, name entry, and the changes above still need retesting on the updated APK. The reported Restomod '26 slowdown has not been measured.
