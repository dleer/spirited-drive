<p align="center">
  <img src="data/logo/spirited_logo.png" alt="Spirited Drive" width="580" />
</p>

<p align="center">
  <em>The Need for Speed</em> Special Edition (1996) on a new open-source engine.<br/>
  An Android-only project for the NVIDIA Shield Tablet and other 32-bit ARM devices.
</p>

<p align="center">
  <a href="https://bytesnrust.com/spirited-drive/"><strong>Website</strong></a> ·
  <a href="https://github.com/dleer/spirited-drive/actions/workflows/android.yml"><strong>Android builds</strong></a> ·
  <a href="https://github.com/BytesNRust/spirited-drive/discussions"><strong>Discussions</strong></a>
</p>

<p align="center">
  <a href="https://github.com/dleer/spirited-drive/actions/workflows/android.yml"><img src="https://github.com/dleer/spirited-drive/actions/workflows/android.yml/badge.svg" alt="Android debug APK build" /></a>
  &nbsp;
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPLv3-blue.svg" alt="License: GPL v3" /></a>
</p>

---

Spirited Drive is a new, open-source engine for the 1996 PC classic. Nothing of the old program runs inside it: every system was written again in portable C, by studying how the original behaves. You bring your own copy of the game, and the engine reads its tracks, cars and sounds.

**This repository now targets Android only.** The app targets Android 7.0/API 24 or later and 32-bit ARM (`armeabi-v7a`), with the NVIDIA Shield Tablet as its first target. This repository does not build or publish desktop or web apps. The experimental debug APK is built by GitHub Actions; see [Android / NVIDIA Shield Tablet](docs/android.md) for game-data setup, build instructions, and hardware-test status.

## Project status

The Android port is experimental and focused on making the original game playable on
the Shield Tablet. Desktop targets, editors, packaging and desktop-specific tools have
been removed from this repository. The app imports game data from a folder selected
with Android's folder picker, validates it, and keeps a private copy for later launches;
it does not read `/sdcard/nfsse` directly and does not accept CD or ISO images.

Recent Android work includes reliable touch selection in the Game Mode menu, Android
Back and Shield Gamepad navigation, and repeatable `armeabi-v7a` APK builds in GitHub
Actions. CI confirms that the APK compiles, but physical-device behavior and performance
still need to be checked on the tablet. See [the changelog](CHANGELOG.md) and
[Android validation notes](docs/android.md#validation-status) for the current evidence.

## Three ways to play

- **Stock '96** — *Factory spec, recalls done.* The 1996 game as it shipped: 4:3 picture, original menus. Nothing is changed but its bugs, and what it takes to run on a computer from today.
- **Restored '96** — *Original paint, new bearings.* The same game on a modern screen: widescreen and smooth motion up to 144 fps. Nothing else is changed.
- **Restomod '26** — *Original block, modern running gear.* Everything in Restored, plus weather, four times of day, night lighting, cars that shine and change colour, a dashboard that lights up, mirror, reverse and rally versions of the tracks, and the lost moon track.

All three modes are available in the Android app. The owner reports that the original Shield Gamepad's basic controls work on the tablet. Gamepad Back now follows the same Escape path as Android system Back; Start pauses a race, while Back opens the in-race menu directly or exits the pause into that menu. This mapping still needs retesting on the tablet. You can switch modes at any time from Game Mode, and each mode keeps its own settings.

## What Restomod adds

The game it could have been with a few more years of development: dozens of additions, large and small, all drawn the way a game of its time would have drawn them.

**All of it in 8-bit colour.** Every frame is 256-colour indexed art, drawn the way the 1996 game drew, with no true-colour stage anywhere. Light adds no paint: dusk, tunnels and street lamps recolour the palette, they never leave it. Glows and shine are dithered, the way 1996 faked a gradient. The patina stays.

- **Turn around: the world is all there.** In 1996 the camera never followed the car all the way round. Turn too far and the view stopped turning, because the road behind you was never drawn. In Restomod the camera follows the car through the full 360 degrees and the whole track is there, in front and behind. Spin, drive the wrong way, or hold **Look back** to see who is on your tail. In 1996 the only way to see behind you was the mirror of the cockpit view; we have kept it, and brought it to the bumper view too. It is real 3D now.
- **A mirror where you need it**: the original had a rear-view mirror in the cockpit view only. Restomod puts one in the bumper view as well.
- **Weather on every track**: rain, storms with lightning and thunder, fog, and snow in the mountains. Every car throws spray, the wet road mirrors the lamps, and in the rain everyone drives with their lights on.
- **Four times of day**: dawn, day, dusk and night, each with its own light and the sun's shadows across the road.
- **Night that glows**: headlight beams on the road and the walls, halos on street lamps, tunnel lights, brake lights and police lights, and reflectors that catch your beams.
- **Cars with a shine**: bodywork that reflects, and more colours for every car.
- **A dashboard that lives**: gauges lit at night in each car's own colour, wipers that keep pace with the rain, drops and snowflakes hitting the glass.
- **Every track again**: mirror, rally and, on circuits, reverse, as switches on the track itself. Gravel, dust and mud on the rally stages.
- **Lunar Springs**: the moon track the PC game never got to show (the story is below).
- **Sharper picture**: 2x and 3x render scale, correct perspective, view distance up to Ultra.
- **More cameras**: the police radar in every view, the replay cameras while you race.
- **Records your way**: a table per track, layout and lap count.

**Always in the workshop.** Restomod's car shine and colours and its track lighting are being tuned track by track and car by car. Expect some reflections in the wrong place, paint that does not take its colour, and tunnels or shadows that look off. The engine is solid; this is art and tuning, and it gets better with every update. Stock '96 and Restored '96 are not affected.

The Android package is game-only. It does not include the desktop track editor or development tools.

## How is this different from a recompilation or a patch?

Spirited Drive is not a patch or recompilation of the 1996 program. It is a new engine that reads your own PC Special Edition game data. This repository packages that engine for Android. That is why:

- **The game can grow.** Night, weather, the free camera, the rally, mirror and reverse layouts and Lunar Springs are not patches over old code. They are features of the new engine.
- **It is open to change.** The engine is readable C under the GPL. The light, lamps and masks of every track are plain files, and mods load without touching your original game files (work in progress).
- **The original is still there.** Stock '96 is the game as it shipped, with only its bugs fixed.

## Customize Game: the garage door is open

One screen for everything the original hid behind typed codes and for what we added. It is in every mode. Stock and Restored keep the original's spirit: there it offers some of the original cheats as switches, the speed units, and the unlock level, so you can open the extras the 1996 game kept for tournament winners without winning them again. Restomod adds everything new, each thing with its own switch. Open it from Game Mode or Options.

- **The original cheats, as switches**: Explode, Nitro, Turbo and the Warrior. The typed codes still work, and races run with a cheat keep their own record table.
- **The hidden tracks**: Lost Vegas, and (Restomod only) **Lunar Springs**, a track on the moon. It was among the PC game's files, but the team ran out of time and the PC version shipped without it; PlayStation players did get to drive it. We found it where they left it, in the PC files, finished the job, and now you can drive it too, with the moon's gravity if you like.
- **Every track again**: mirrored and as a rally stage in every mode; the circuits in reverse (pick Reverse in Track Select) in Restomod.
- **The Warrior as your rival**, not only as your car.
- **Car colours** (Restomod): more paints for every car.
- **Difficulty** (Restomod): Easy, Original or Hard, for rivals, police and traffic together.
- **Seeing behind** (Restomod): the full 360 camera with a Look back button, and a mirror in the bumper view as in the cockpit view.
- **More cameras** (Restomod): the replay cameras while you race, and the police radar in the exterior views.
- **Your dash**: speed in mph or km/h, and the map, the gear lever or nothing in the dash box.

## Network races

The game includes experimental **local-network races** in all three modes. They are **very beta**, and Android network play has not yet been verified on the Shield Tablet. The Multiplayer screen has three tiles: host, join or watch a race. There is no way to join an internet game from the menus yet. [How to play](docs/online.md).

## Install

This repository provides Android APKs for testing, targeting Android 7.0/API 24 or later on 32-bit ARM. Pull requests produce a debug APK; pushes to `main` and manual workflow runs on `main` also produce a signed release-variant APK. The signed artifact is not a Play Store release:

Open a successful [Android APK workflow run](https://github.com/dleer/spirited-drive/actions/workflows/android.yml) and download the `shield-tablet-armv7-debug` artifact, or the signed `shield-tablet-armv7-release` artifact from a `main` run. The signed artifact contains `Spirited Drive.apk`. Artifacts are kept for 14 days. The APK is also buildable from source; see [Android build instructions](docs/android.md).

On first start, the app explains that game data is required, then opens the Android folder picker so you can choose your own PC Special Edition game-data folder. The app verifies the files and copies them into private app storage. See [Using your game data](docs/android.md#using-your-game-data) for details.

## You need the original game

Spirited Drive contains no EA content. You need your own copy of ***The Need for Speed* Special Edition for PC (1996)**, in English and German; the European release works too. The 1995 DOS-only CD, the Japanese edition, the console versions and patched or "no-CD" copies don't: see [which file](docs/exe-tables.md#which-file). Please don't ask for, or share, copies of the game. Choose a folder containing its files when the Android folder picker appears; the app imports the verified files into private storage.

## Questions

- **Can I play it like the original?** Yes: pick **Stock '96**.
- **Does it send anything?** The Android release configuration checks for updates and sends anonymous counters containing the game version and system (Android); the API keeps daily totals, not IP addresses or IDs. The first-run screen explains this before the game starts. Turn updates and counters off in **Customize Game**, page 3, **Updates and statistics**. See [privacy](https://bytesnrust.com/spirited-drive/privacy/) for details.
- **Usage data** is separate and off unless you opt in at first setup. It covers sessions, races and their settings, screens and options, network games (never who you play with), and unexpected closes. It is linked only by a random ID on your device; no IP is stored. Change it in **Customize Game**, page 3, **Updates and statistics**. The same page explains how to request deletion.

## Help and feedback

- Something wrong? [Open an issue](https://github.com/BytesNRust/spirited-drive/issues) and attach `spirited-drive.log` (**Customize Game**, page 3, **Open the log folder**). Please don't attach files from the original game.
- [Android / NVIDIA Shield Tablet](docs/android.md) · [Keys](docs/keys.md) · [Settings](docs/settings.md)
- [Project plan](ROADMAP.md) · [Changelog](CHANGELOG.md)

## Thanks

Spirited Drive stands on the work of people who opened this game up long before us.

- **Denis Auroux** wrote *The Unofficial Need for Speed File Format Specifications* (1995–96), the first map of the game's files, and TRACKED, a track editor for it.
- **Ian Brown** extended them to the Special Edition (1996).
- **Jeff H.** of 1amStudios worked the formats out further and rebuilt the game in [OpenNFS1](https://github.com/jeff-1amstudios/OpenNFS1).

Our file readers started from their notes. We used their layouts, not their code, checked every field against the 1996 program and the CD, and kept their names where they fit.

The Android game is built with [SDL 3](https://libsdl.org) and [stb_image](https://github.com/nothings/stb) by Sean Barrett. Their licences are in [NOTICE.md](NOTICE.md).

## Credits

Made by **Bytes & Rust**. Much of the code is written with AI coding agents, directed, reviewed and tested by the maintainers. Code under the [GPL v3](LICENSE). The game data, names and trademarks belong to their owners. This project is not affiliated with or endorsed by Electronic Arts.
