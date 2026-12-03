# Android project plan

This repository now targets Android only. The first target is the NVIDIA Shield Tablet: Android 7.0/API 24, 32-bit ARM (`armeabi-v7a`), Tegra K1, and 2 GB RAM. The app requires game data supplied by the player and does not include EA assets.

## Status and next steps

- [x] Build a game-only SDL3 Android app for API 24+ and `armeabi-v7a`.
- [x] Scan `/sdcard/nfsse` and mounted storage volumes for player-owned PC Special Edition data, validate it, and read it in place without importing or modifying the source.
- [x] Build and publish the debug APK as a GitHub Actions artifact.
- [ ] Rebuild and install the updated APK on a physical Shield Tablet; verify shared-storage permission and direct `nfsse` reads on internal and removable storage, source data remains unchanged, name entry, and saved settings.
- [ ] Test Android Back and original Shield Gamepad Start/Back, buttons, and axes through the menus and a complete race.
- [ ] Measure stability, frame pacing, and memory use on the 2 GB Tegra K1; investigate the reported Restomod '26 slowdown with device measurements before tuning.
- [ ] After hardware validation, decide whether to prepare a signed Android release.

The APK build and manual device-test checklist are documented in [docs/android.md](docs/android.md). Update these items only when the corresponding CI or hardware evidence is available.
