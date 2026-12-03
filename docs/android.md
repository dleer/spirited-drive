# Android: NVIDIA Shield Tablet

This is the experimental Android port for the NVIDIA Shield Tablet (Tegra K1, 32-bit ARM, Android 7.0/API 24, 2 GB RAM) and its original Shield Gamepad. It packages the existing game engine with SDL3's Android runtime as a game-only app. The desktop track editor and development tools are not in the APK. The build targets API 24 and the `armeabi-v7a` ABI, tuned for Cortex-A15; newer CPUs can run it if they support 32-bit ARM apps, while 64-bit-only devices need a separate ABI build.

## What the APK includes

- The APK contains the Android activity, the native `tnfs` game target, and SDL3. It does not contain EA game data, the original game executable, a desktop editor, or other desktop builds.
- You need your own PC copy of *The Need for Speed Special Edition* (1996) and its game files. This project does not distribute them.
- Pull requests and non-`main` branches produce a debug APK for installation and testing. Pushes to `main` and manual workflow runs on `main` also produce a signed release-variant APK for device testing. Signing does not make it a Play Store release. The native code is configured with `TNFS_RELEASE=ON`, so it has no source-tree data fallback. Update checks and anonymous version/system counts are enabled; optional usage data remains opt-in.
- The new-install default is Stock '96, and Android defaults to two render workers. Other modes remain available. Stock's existing profile uses the lowest render scale and disables the Restomod-only effects.
- The app uses SDL's gamepad path for standard buttons and axes. Start pauses a race; gamepad Back maps to Escape for race-menu navigation, and Android system Back is forwarded to SDL as Escape. The owner reports that basic original Shield Gamepad controls work on the tablet; these navigation changes await retesting on the updated APK.

## Importing your game data

On first start, choose **CD or folder** to open Android's folder picker. Select the folder that contains the files from your own PC Special Edition game, not a broad parent such as Downloads: folder import copies every file and subfolder inside the selected tree. The app does not request broad shared-storage access.

The Android activity reads the selected folder through the document provider and copies it using a 64 KiB buffer into a temporary directory in app-private storage. The existing native validation and import flow then installs accepted files into the app's private user data. The temporary copy is removed after the import attempt; the selected source is not modified. Use the folder picker if an import fails. ISO import remains available on desktop builds, but is not offered on Android.

## Build

The app's minimum Android version is API 24; it compiles against API 35 and builds only `armeabi-v7a`. CI uses JDK 17, Gradle 8.12, Android build-tools 35.0.0, NDK 28.2.13676358, and CMake 3.31.6. CMake builds the pinned SDL 3.4.10 source; Gradle fetches that exact SDL revision on the first build.

For a local build, install JDK 17 and Android SDK command-line tools. Set `ANDROID_HOME` or `ANDROID_SDK_ROOT`, then install the pinned SDK components:

```text
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" "ndk;28.2.13676358" "cmake;3.31.6"
```

From `android/`, run the checked-in Gradle wrapper:

```sh
./gradlew --no-daemon :app:assembleDebug
```

On Windows, run `.\gradlew.bat --no-daemon :app:assembleDebug`. The first build clones SDL into the ignored `android/SDL/` directory and checks its pinned commit. The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. Install it on a connected device with:

```sh
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions artifact

The Android-only workflow, [`.github/workflows/android.yml`](../.github/workflows/android.yml), runs on pull requests, pushes to `main`, or manual dispatches. This avoids duplicate builds from both a branch push and its pull-request event. It installs the pinned Android SDK/NDK/CMake components, runs `./gradlew --no-daemon :app:assembleDebug` from `android/`, and uploads `shield-tablet-armv7-debug` for 14 days. On pushes to `main` and manual dispatches targeting `main`, it also signs `:app:assembleRelease` with the `ANDROID_KEYSTORE_BASE64` and `ANDROID_KEYSTORE_PASSWORD` repository secrets, verifies the APK signature, and uploads `shield-tablet-armv7-release-signed` for 14 days. The signing step runs only on `main`; PR builds continue to produce the debug artifact without using signing secrets. The workflow expects one private-key entry in the keystore and uses the configured password for both the keystore and key. Open the repository's [Android debug APK workflow runs](https://github.com/dleer/spirited-drive/actions/workflows/android.yml), select a successful run, and download the artifact from its **Artifacts** section.

## Validation status

GitHub Actions has built the `armeabi-v7a` debug APK; the signed release-variant path runs only on `main` and remains unverified until such a run completes. The owner reports that the app runs on a Shield Tablet, extracted-folder import works, and basic gamepad controls work. Earlier logcat showed Android cancelling the document picker's activity result when opening DocumentsUI; the activity launch mode was changed in the APK from Actions run 47204536418. Android now supports folder import only. Name entry and Start/Back also need retesting. The reported Restomod '26 rate of roughly 3 FPS is an estimate, not a measured frame-time result. No local build was run, and CI does not launch an emulator or test physical hardware. A successful CI build is not evidence of physical Shield compatibility.

On the tablet, verify first-run folder import, relaunch with saved data/settings, menu navigation, name entry, Android Back, Shield Gamepad Start/Back (Back should open the in-race menu), acceleration/braking/steering, and a complete race. Check stability and frame pacing first in Stock '96, then in the other profiles. For performance reports, capture renderer/device details and median, p95 and p99 frame times across repeated runs; do not infer acceleration or a gain from GLES support alone.
