#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf build app/build .gradle output/*.apk output/*.zip
echo "Clean."
