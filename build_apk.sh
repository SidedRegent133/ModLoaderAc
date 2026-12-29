#!/usr/bin/env bash
# language: bash | file: build_apk.sh | runtime: Linux/WSL with JDK 17+, Android SDK, NDK r26+ | target: verify injector then assembleDebug
set -euo pipefail
cd "$(dirname "$0")"
INJ=app/src/main/assets/injector
if [ ! -s "$INJ" ]; then
  echo "missing $INJ: build injector.cpp with the NDK (aarch64-linux-android33-clang++) and copy it there" >&2
  exit 1
fi
if ! readelf -l "$INJ" | grep -q 'linker64'; then
  echo "$INJ is not a dynamic Bionic binary (no /system/bin/linker64 interpreter). rebuild with the NDK." >&2
  exit 1
fi
if [ ! -x ./gradlew ]; then
  gradle wrapper --gradle-version 8.7
fi
./gradlew assembleDebug
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
