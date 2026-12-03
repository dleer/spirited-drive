# Android: NVIDIA Shield Tablet

This is the initial Android port path for the NVIDIA Shield Tablet (Tegra K1, 32-bit ARM, Android 7.0/API 24, 2 GB RAM) and its original Shield Gamepad. It adds a game-only SDL3 Android app; the desktop track editor is not part of the Android package. Android builds use API 24 as the minimum and the `armeabi-v7a` ABI, tuned for Cortex-A15. Newer CPUs can run this binary when they support 32-bit ARM apps; 64-bit-only devices need a separate ABI build.

## Port plan and implementation

- The game remains the existing C99 engine and SDL3 renderer, hosted by SDL3's Android Activity. The Android Gradle project builds only the `tnfs` game target as `libmain.so`.
- CMake uses SDL3's Android build from the pinned SDL 3.4.10 release. Gradle fetches that exact SDL revision as part of the build.
- On first start, Android's Storage Access Framework lets the player choose their own PC Special Edition game-data folder. Java copies it in bounded-memory chunks to a temporary app-private directory; the existing native validation and import flow then installs it into the app's private user data. The temporary copy is removed after import.
- SDL's existing gamepad path is retained. It already enumerates SDL gamepads and maps standard gamepad buttons and axes to the game's menu and driving controls. No Shield-specific remapping is applied without evidence from the physical controller.
- The new-install default is Stock '96, and Android defaults to two render workers. The other modes remain available. Stock's existing profile uses the lowest render scale and disables the Restomod-only effects.

## Build

Install JDK 17 and Android SDK command-line tools. Set `ANDROID_HOME` or `ANDROID_SDK_ROOT`, then install the pinned SDK components:

```text
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" "ndk;28.2.13676358" "cmake;3.31.6"
```

From `android/`, run the checked-in Gradle wrapper (`8.12`):

```sh
./gradlew :app:assembleDebug
```

On Windows, run `.\gradlew.bat :app:assembleDebug`. The first build clones SDL into the ignored `android/SDL/` directory and checks its pinned commit. The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. Install it on a connected device with:

```sh
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

The app requests access to the selected folder through Android's document picker; it does not request broad shared-storage access. Keep the original game data on the tablet or a connected storage device before importing it. This project does not distribute EA game data.

## Validation status

The Android source/build configuration has not been built in this environment because the Android SDK, NDK, Gradle, CMake, Ninja, native compiler and ADB are unavailable. The Shield Tablet and original Shield Gamepad are also not connected, so launch, frame pacing, memory use, storage import and controller mapping remain to be verified on hardware. A successful desktop build or Android emulator run is not evidence of physical Shield compatibility.

GitHub Actions also builds this debug APK on pushes, pull requests, and manual dispatch; download the `shield-tablet-armv7-debug` artifact from the run. The workflow is `.github/workflows/android.yml`.

On the tablet, verify first-run folder import, relaunch with saved data/settings, menu navigation, acceleration/braking/steering, face and shoulder buttons, pause/resume, and a complete race. Check stability and frame pacing first in Stock '96, then in the other profiles; reduce effects if the Tegra K1 or 2 GB memory budget is exceeded.
