#!/usr/bin/env bash
# Clean build of debug + release APKs, then packaging (see scripts/package.sh).
set -euo pipefail
cd "$(dirname "$0")/.."
if [ -f gradle/wrapper/gradle-wrapper.jar ]; then
  chmod +x gradlew
  GRADLE=./gradlew
elif command -v gradle >/dev/null 2>&1; then
  GRADLE=gradle
else
  echo "ERROR: gradle/wrapper/gradle-wrapper.jar is missing and no 'gradle' command is installed." >&2
  echo "       Install Gradle 8.9 and run:  gradle wrapper --gradle-version 8.9" >&2
  exit 1
fi
$GRADLE --no-daemon testDebugUnitTest
$GRADLE --no-daemon clean
$GRADLE --no-daemon assembleDebug
$GRADLE --no-daemon assembleRelease
"$(dirname "$0")/package.sh"
