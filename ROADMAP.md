# Android project plan

This repository now targets Android only. The first target is the NVIDIA Shield Tablet: Android 7.0/API 24, 32-bit ARM (`armeabi-v7a`), Tegra K1, and 2 GB RAM. The app requires game data supplied by the player and does not include EA assets.

## Status and next steps

- [x] Build a game-only SDL3 Android app for API 24+ and `armeabi-v7a`.
- [x] Import a player-selected PC Special Edition data folder through Android's Storage Access Framework.
- [x] Build and publish the debug APK as a GitHub Actions artifact.
- [ ] Install and launch on a physical Shield Tablet; verify folder import and saved settings.
- [ ] Test original Shield Gamepad buttons and axes through the menus and a complete race.
- [ ] Measure stability, frame pacing, and memory use on the 2 GB Tegra K1; address any device-specific issues.
- [ ] After hardware validation, decide whether to prepare a signed Android release.

The APK build and manual device-test checklist are documented in [docs/android.md](docs/android.md). Update these items only when the corresponding CI or hardware evidence is available.
