# Android: NVIDIA Shield Tablet

This is the experimental Android port for the NVIDIA Shield Tablet (Tegra K1, 32-bit ARM, Android 7.0/API 24, 2 GB RAM) and its original Shield Gamepad. It packages the existing game engine with SDL3's Android runtime as a game-only app. The desktop track editor and development tools are not in the APK. The build targets API 24 and the `armeabi-v7a` ABI, tuned for Cortex-A15; newer CPUs can run it if they support 32-bit ARM apps, while 64-bit-only devices need a separate ABI build.

## What the APK includes

- The APK contains the Android activity, the native `tnfs` game target, and SDL3. It does not contain EA game data, the original game executable, a desktop editor, or other desktop builds.
- You need your own PC copy of *The Need for Speed Special Edition* (1996) and its game files. This project does not distribute them.
- Pull requests and non-`main` branches produce a debug APK for installation and testing. Pushes to `main` and manual workflow runs on `main` also produce a signed release-variant APK for device testing. Signing does not make it a Play Store release. The native code is configured with `TNFS_RELEASE=ON`, so it has no source-tree data fallback. Update checks and anonymous version/system counts are enabled; optional usage data remains opt-in.
- The new-install default is Stock '96, and Android defaults to two render workers. Other modes remain available. Stock's existing profile uses the lowest render scale and disables the Restomod-only effects.
- The app uses SDL's gamepad path for standard buttons and axes. Start pauses a race; Android system Back and Shield Gamepad Back both send Escape. Escape opens the in-race menu during a running race, or exits the pause and opens the menu if the race is already paused. The owner reports that basic original Shield Gamepad controls work on the tablet; this Back-button fallback awaits device retesting.

## Using your game data

On first start, the app explains that game data is required, then opens Android's folder picker. Choose the folder containing your own PC Special Edition game files. The app verifies the files and recursively copies them into private app storage; it does not read game data directly from shared storage, and it does not accept CD or ISO images. On later launches, the imported private copy is reused. Canceling the explanation or picker leaves the import incomplete so the app can be tried again later.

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

The first build clones SDL into the ignored `android/SDL/` directory and checks its pinned commit. The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. Install it on a connected device with:

```sh
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

The Android build uses version code `GITHUB_RUN_NUMBER` in Actions (with `1` as the local fallback) and a readable version name such as `0.13.1-build.123`. This makes later CI builds installable as upgrades instead of being rejected for reusing version code `1`.

## Release signing and upgrades

Release APKs use one stable private-key keystore so Android accepts updates over an installed release build. Never commit the keystore or its passwords. Generate one locally, for example:

```sh
keytool -genkeypair -v -keystore spirited-drive-release.jks -alias spirited-drive \
  -keyalg RSA -keysize 2048 -validity 10000
base64 -w 0 spirited-drive-release.jks > spirited-drive-release.jks.base64
```

Add the base64 contents as the repository secret `ANDROID_KEYSTORE_BASE64` and the keystore password as `ANDROID_KEYSTORE_PASSWORD`. The workflow reads those secrets only on `main` release builds, verifies the APK signature, and uses the same password for the single private-key entry. If the secrets are absent, local and CI release builds fall back to the debug key for testing; those APKs are not suitable for upgrading a release signed with the stable key.

An APK signed with a different key cannot update an existing installation. If the currently installed build was signed with an older debug or other key, uninstall it once, install the stable-key release, and keep the keystore safe for all future builds. Installing later stable-key builds can then use `adb install -r`.

## GitHub Actions artifact

The Android-only workflow, [`.github/workflows/android.yml`](../.github/workflows/android.yml), runs on pull requests, pushes to `main`, or manual dispatches. This avoids duplicate builds from both a branch push and its pull-request event. It installs the pinned Android SDK/NDK/CMake components, runs `./gradlew --no-daemon :app:assembleDebug` from `android/`, and uploads `shield-tablet-armv7-debug` for 14 days. On pushes to `main` and manual dispatches targeting `main`, it also builds `:app:assembleRelease`; when the stable secrets are present that APK uses the repository keystore, and otherwise it uses the debug key as a test fallback. The workflow verifies the APK signature, names the release file `Spirited Drive.apk`, and uploads it in `shield-tablet-armv7-release` for 14 days. The signing step runs only on `main`; PR builds continue to produce the debug artifact without using signing secrets. The workflow expects one private-key entry in the keystore and uses the configured password for both the keystore and key. Open the repository's [Android debug APK workflow runs](https://github.com/dleer/spirited-drive/actions/workflows/android.yml), select a successful run, and download the artifact from its **Artifacts** section.

## Validation status

GitHub Actions successfully built the `armeabi-v7a` debug APK at [run 47228890289](https://github.com/dleer/spirited-drive/actions/runs/47228890289). The signed release-variant path runs only on `main` and remains unverified until such a run completes. Earlier logcat showed Android cancelling the document picker's activity result when opening DocumentsUI; the activity launch mode was changed in the APK from Actions run 47204536418. The folder picker and private import need retesting on the tablet. The Game Mode touch fix translates SDL finger events into the menu's pointer path, but it still needs physical-device retesting. Name entry and Start/Back also need retesting. The reported Restomod '26 rate of roughly 3 FPS is an estimate, not a measured frame-time result. No local build was run, and CI does not launch an emulator or test physical hardware. A successful CI build is not evidence of physical Shield compatibility.

On the tablet, verify the first-run folder picker and import from internal and removable storage. Confirm that the source remains unchanged and that relaunch reuses the private copy; test saved data/settings, menu navigation, name entry, Android Back, Shield Gamepad Start/Back (Back should open the in-race menu), acceleration/braking/steering, and a complete race. Check stability and frame pacing first in Stock '96, then in the other profiles. For performance reports, capture renderer/device details and median, p95 and p99 frame times across repeated runs; do not infer acceleration or a gain from GLES support alone.
