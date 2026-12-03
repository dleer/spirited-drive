# Changelog

This changelog tracks the Android-only project. Older versioned release notes remain in [RELEASE_NOTES.md](RELEASE_NOTES.md).

## Unreleased

- Set this repository's project scope to Android, initially targeting the NVIDIA Shield Tablet and other compatible 32-bit ARM devices.
- Added an SDL3 Android app for API 24+ and a first-run folder import for player-owned PC Special Edition game data; no EA game data is bundled.
- Added a GitHub Actions build for the `armeabi-v7a` debug APK and an artifact download path.
- Verified APK compilation and packaging in [GitHub Actions](https://github.com/dleer/spirited-drive/actions/runs/47156189385). Physical Shield Tablet, game-data import, and original Shield Gamepad behavior remain unverified.
