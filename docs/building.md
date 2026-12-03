# Building for Android

Spirited Drive is an Android-only C99 + SDL3 application. It targets Android
7.0/API 24 or later and the `armeabi-v7a` ABI, with Cortex-A15 as the
performance floor. Desktop, web, editor and packaging builds are not supported
by this repository.

## Requirements

Install JDK 17 and the Android SDK command-line tools, then install:

```text
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" "ndk;28.2.13676358" "cmake;3.31.6"
```

Set `ANDROID_HOME` or `ANDROID_SDK_ROOT`, then build from `android/`:

```sh
./gradlew --no-daemon :app:assembleDebug
```

The first build fetches the pinned SDL 3.4.10 checkout into the ignored
`android/SDL/` directory. The APK is written to
`android/app/build/outputs/apk/debug/app-debug.apk`.

Install it on a connected device with:

```sh
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

See [Android / NVIDIA Shield Tablet](android.md) for game-data setup,
release signing, and device validation.

## CI

The only build workflow is
[`.github/workflows/android.yml`](../.github/workflows/android.yml). It builds
the debug `armeabi-v7a` APK on pull requests, pushes to `main`, and manual
dispatches. Main-branch runs also build and verify the release APK when signing
secrets are configured.

CI does not run an emulator or validate physical hardware. A successful build
is not evidence of Shield Tablet performance or compatibility.
