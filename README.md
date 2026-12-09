# ZooSounds

A Kotlin / Jetpack Compose Android app with Material 3, original eyeless Canvas illustrations, and offline audio, including the supplied animal clips.

## Run
Open this project in Android Studio, sync Gradle, and run `app` on Android 10 (API 29) or newer. The existing package ID is `com.optiks.wildecho`; the installed app is named **ZooSounds**.

```sh
./gradlew :app:assembleDebug :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

## Features
- Search 59 animals by name or sound; filter All, Farm, Jungle, Ocean, or Birds.
- Quick playback, persistent favorites, and a full player with animated waveform, seeking, volume, looping, facts, and sharing.
- Ten-question sound quiz with locked answers, correct/incorrect feedback, scoring, results, and replay.
- Persistent Material 3 navigation, local listening preferences, and an explorer profile summary.
- Bundled audio works without an account, permissions, or internet. Playback pauses when the app leaves the foreground.

## Assets
The eyeless illustrations are drawn with Compose Canvas. Playback audio is bundled in `app/src/main/res/raw`, with short names such as `lion.wav` and `cow_2.wav`. Alternate calls can be selected in the player. Cartoon and fantasy files are labeled as effects; animals without a clip have disabled playback.

See [audio documentation](docs/audio.md) for missing recordings and [source mapping](docs/audio-sources.json) for original filenames. The waveform is decorative, not a sampled visualization.

Preferences and favorites are stored locally using SharedPreferences. No analytics, login service, or network backend is used.
