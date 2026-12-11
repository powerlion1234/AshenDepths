#!/usr/bin/env bash
# Copies the built APKs to ./output and creates output/AshenDepths-Android.zip:
#   AshenDepths-Android/{source/, APK/, README.md, GAME_SPEC.md}
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p output

DEBUG_APK="app/build/outputs/apk/debug/app-debug.apk"
if [ ! -f "$DEBUG_APK" ]; then echo "ERROR: debug APK not found at $DEBUG_APK (run the build first)" >&2; exit 1; fi

# The release APK name depends on the signing configuration, so detect the real file.
RELEASE_APK=""
for name in AshenDepths-release.apk app-release.apk app-release-unsigned.apk; do
  if [ -f "app/build/outputs/apk/release/$name" ]; then RELEASE_APK="app/build/outputs/apk/release/$name"; break; fi
done
if [ -z "$RELEASE_APK" ]; then
  echo "ERROR: no release APK found in app/build/outputs/apk/release/:" >&2
  ls -l app/build/outputs/apk/release/ >&2 || true
  exit 1
fi

cp "$DEBUG_APK" output/AshenDepths-debug.apk
cp "$RELEASE_APK" output/AshenDepths-release.apk

STAGE="$(mktemp -d)/AshenDepths-Android"
mkdir -p "$STAGE/source" "$STAGE/APK"
# source tree (no local SDK config, no build caches, no .git)
tar -c --exclude='*/build' --exclude='.gradle' --exclude='local.properties' --exclude='*.iml' \
  app scripts .github gradle settings.gradle.kts build.gradle.kts gradle.properties gradlew gradlew.bat \
  README.md GAME_SPEC.md .gitignore 2>/dev/null | tar -x -C "$STAGE/source"
cp output/AshenDepths-debug.apk output/AshenDepths-release.apk "$STAGE/APK/"
cp README.md GAME_SPEC.md "$STAGE/"
rm -f output/AshenDepths-Android.zip
( cd "$(dirname "$STAGE")" && zip -qr "$OLDPWD/output/AshenDepths-Android.zip" AshenDepths-Android )
echo "Wrote:"
ls -lh output/AshenDepths-debug.apk output/AshenDepths-release.apk output/AshenDepths-Android.zip
