# Ashen Depths

2D top-down action adventure for Android (Kotlin, `SurfaceView` + Canvas, no external assets, no third-party libraries).
Built from `GAME_SPEC.md`: 4 regions, 5 bosses, 6 enemy types, 29 rooms, 3 weapons, 3 abilities, 6 upgrades,
procedural audio and a save system. All graphics and sound are generated in code.

## Build

Requirements: JDK 17, Android SDK (platform 35). Gradle 8.9 / AGP 8.7.3 / Kotlin 1.9.25.

```bash
# one-time (the wrapper JAR is a binary and is not included in this source drop)
gradle wrapper --gradle-version 8.9

./gradlew testDebugUnitTest assembleDebug assembleRelease
# or: scripts/build.sh   -> copies APKs to output/
```

Outputs: `app/build/outputs/apk/debug/app-debug.apk`, `app/build/outputs/apk/release/AshenDepths-release.apk`
(the release build is signed with the debug key so it is installable for testing; add a real signing config for the store).

GitHub Actions (`.github/workflows/build.yml`) installs Gradle itself and uploads both APKs as artifacts.

> **Status:** this source was written without access to a compiler or Android SDK. It has never been built or run.
> Expect to fix a few compile errors on the first build, then play-test and tune numbers.

## Termux (Android, ARM64) - untested instructions

```bash
pkg update && pkg upgrade -y
pkg install -y git openjdk-17 wget curl unzip zip nano findutils coreutils aapt apksigner gradle
mkdir -p $HOME/android-sdk
export ANDROID_HOME=$HOME/android-sdk ANDROID_SDK_ROOT=$HOME/android-sdk
echo 'export ANDROID_HOME=$HOME/android-sdk; export ANDROID_SDK_ROOT=$ANDROID_HOME' >> ~/.bashrc
# Install Android command-line tools into $ANDROID_HOME/cmdline-tools/latest (download from developer.android.com,
# "Command line tools only"), then:
yes | sdkmanager --licenses
sdkmanager "platforms;android-35" "build-tools;35.0.0"
git clone YOUR_GITHUB_REPOSITORY_URL AshenDepths && cd AshenDepths
chmod +x gradlew scripts/*.sh
echo "sdk.dir=$HOME/android-sdk" > local.properties          # must match the real SDK path
gradle wrapper --gradle-version 8.9                           # only if gradle-wrapper.jar is missing
scripts/build.sh                                              # clean + debug + release + ZIP into ./output
```

Known Termux caveat: Google's `aapt2` binary is x86-64 only. If Gradle fails with an `aapt2` error, install Termux's
`aapt2` package and add `android.aapt2FromMavenOverride=/data/data/com.termux/files/usr/bin/aapt2` to
`~/.gradle/gradle.properties`.

Copy results: `termux-setup-storage; mkdir -p /sdcard/Download; cp output/AshenDepths-* /sdcard/Download/`,
inspect with `aapt dump badging output/AshenDepths-debug.apk`.

## Release signing (later)

The release build currently reuses the debug keystore for test installs. For store releases create a keystore outside
the repository, read its path/passwords from `~/.gradle/gradle.properties` or environment variables in a `signingConfigs`
block in `app/build.gradle.kts`, and never commit keys or passwords.

## Controls (landscape, logical 960x540)

* Left screen half: dynamic joystick. Right: ATTACK, DODGE (stamina 25, 180 ms, i-frames 140 ms), SPECIAL.
* USE button appears next to switches, checkpoints, shrines, pedestals and chests.
* Small chips cycle weapon / special once more than one is unlocked. Settings: left-handed layout, opacity, volumes, shake, vibration.

## Progression

Regions: Ashen Entry -> Rooted Hollow -> Forgotten Foundry -> Hollow Citadel -> Central Heart.
Each region: 5 rooms (entry, combat + switch, hazard, guardian with key, combat + checkpoint), a boss arena and a hidden
treasure room (open the gate with the switch, bring the guardian's key to the chest). Core fragments unlock the next region.
Root Spear (region 2) and Forge Hammer (region 3) are on pedestals; Ember Heart / Quick Recovery are bought at shrines with ash shards.

## Layout

```
app/src/main/java/com/ashendepths/game/
  engine/ core/ entities/ enemies/ bosses/ combat/ world/ input/ rendering/ effects/ audio/ progression/ save/ ui/
app/src/test/java/com/ashendepths/game/   unit tests (physics, combat, progression/save, world, audio)
```

## Known gaps

* No instrumented (on-device) tests; audio threads and rendering are untested.
* Balance numbers follow the spec but are untuned.
* `gradle-wrapper.jar` must be generated once (see Build).
