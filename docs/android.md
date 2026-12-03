# Android: NVIDIA Shield Tablet

This is the experimental Android port for the NVIDIA Shield Tablet (Tegra K1, 32-bit ARM, Android 7.0/API 24, 2 GB RAM) and its original Shield Gamepad. It packages the existing game engine with SDL3's Android runtime as a game-only app. The desktop track editor and development tools are not in the APK. The build targets API 24 and the `armeabi-v7a` ABI, tuned for Cortex-A15; newer CPUs can run it if they support 32-bit ARM apps, while 64-bit-only devices need a separate ABI build.

## What the APK includes

- The APK contains the Android activity, the native `tnfs` game target, and SDL3. It does not contain EA game data, the original game executable, a desktop editor, or other desktop builds.
- You need your own PC copy of *The Need for Speed Special Edition* (1996) and its game files. This project does not distribute them.
- This is a debug APK for installation and testing, not a Play Store or signed release package. Its native code is configured with `TNFS_RELEASE=ON`, so it has no source-tree data fallback. Update checks and anonymous version/system counts are enabled; optional usage data remains opt-in.
- The new-install default is Stock '96, and Android defaults to two render workers. Other modes remain available. Stock's existing profile uses the lowest render scale and disables the Restomod-only effects.
- The app uses SDL's existing gamepad path for standard buttons and axes. No Shield-specific remapping has been added; the original Shield Gamepad has not yet been tested on hardware.

## Importing your game data

On first start, the Android Storage Access Framework opens a folder picker. Choose the folder containing the files from your own PC Special Edition game. The app does not request broad shared-storage access.

The Android activity reads the selected folder through the document provider and copies it using a 64 KiB buffer into a temporary directory in app-private storage. The existing native validation and import flow then installs the accepted files into the app's private user data. The temporary copy is removed after the import attempt; the selected source folder is not modified. The picker can be used again if the import fails.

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

The Android-only workflow, [`.github/workflows/android.yml`](../.github/workflows/android.yml), runs on every push, pull request, or manual dispatch. It installs the pinned Android SDK/NDK/CMake components, runs `./gradlew --no-daemon :app:assembleDebug` from `android/`, and uploads the APK as `shield-tablet-armv7-debug` for 14 days. Open the repository's [Android debug APK workflow runs](https://github.com/dleer/spirited-drive/actions/workflows/android.yml), select a successful run, and download the artifact from its **Artifacts** section. The artifact is a CI build, not a release download.

## Validation status

GitHub Actions successfully built the `armeabi-v7a` debug APK in the linked run. This confirms that the Android package compiled and was produced; the workflow does not launch it in an emulator or test it on a physical device. No local build was run. The NVIDIA Shield Tablet and original Shield Gamepad have not been tested, so app launch, folder import on-device, frame pacing, memory use, and controller mapping remain unverified. A successful CI build is not evidence of physical Shield compatibility.

On the tablet, verify first-run folder import, relaunch with saved data/settings, menu navigation, acceleration/braking/steering, face and shoulder buttons, pause/resume, and a complete race. Check stability and frame pacing first in Stock '96, then in the other profiles; reduce effects if the Tegra K1 or 2 GB memory budget is exceeded.
