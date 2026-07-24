#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SDK_DIR="${ANDROID_HOME:-$HOME/Android/Sdk}"
PLATFORM="${ANDROID_PLATFORM:-android-34}"
BUILD_TOOLS="${ANDROID_BUILD_TOOLS:-34.0.0}"
JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-amd64}"
OUT="${SCRIPT_DIR}/build/out"
CLEAN=0

while [ $# -gt 0 ]; do
  case "$1" in
    --clean) CLEAN=1; shift ;;
    *) shift ;;
  esac
done

if [ "$CLEAN" = "1" ]; then
  rm -rf "$SCRIPT_DIR/build"
fi

mkdir -p "$OUT" "$SCRIPT_DIR/build/gen" "$SCRIPT_DIR/build/classes"

if [ ! -d "$SDK_DIR" ]; then
  echo "ERROR: ANDROID_HOME not set or SDK not found at $SDK_DIR"
  exit 1
fi

echo "AAPT compile..."
"$SDK_DIR/build-tools/$BUILD_TOOLS/aapt" compile -o "$SCRIPT_DIR/build/gen/res.ap_" "$SCRIPT_DIR/app/res" || true

echo "AAPT package..."
"$SDK_DIR/build-tools/$BUILD_TOOLS/aapt" package -f -m \
  -J "$SCRIPT_DIR/build/gen" \
  -M "$SCRIPT_DIR/app/AndroidManifest.xml" \
  -S "$SCRIPT_DIR/app/res" \
  -I "$SDK_DIR/platforms/$PLATFORM/android.jar" \
  -F "$OUT/resources.ap_"

echo "JAVAC..."
"$JAVA_HOME/bin/javac" -source 1.8 -target 1.8 \
  -bootclasspath "$SDK_DIR/platforms/$PLATFORM/android.jar" \
  -d "$SCRIPT_DIR/build/classes" \
  $(find "$SCRIPT_DIR/app/src" -name "*.java")

echo "DEX..."
"$SDK_DIR/build-tools/$BUILD_TOOLS/d8" --min-api 21 --output "$OUT" \
  "$SCRIPT_DIR/build/classes"/*.class

if [ -d "$SCRIPT_DIR/app/assets" ]; then
  cp -r "$SCRIPT_DIR/app/assets" "$OUT/assets" || true
fi

echo "APKBuilder..."
"$SDK_DIR/build-tools/$BUILD_TOOLS/apkbuilder" "$OUT/unsigned.apk" -u -z "$OUT/resources.ap_" -f "$OUT/classes.dex"

echo "Sign..."
if [ ! -f "$SCRIPT_DIR/release.jks" ]; then
  "$SDK_DIR/build-tools/$BUILD_TOOLS/keytool" -genkeypair -keystore "$SCRIPT_DIR/release.jks" \
    -alias hypercharge -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass hypercharge -keypass hypercharge \
    -dname "CN=Hyper Charging+, OU=Development, O=Hyper, L=Unknown, S=Unknown, C=US"
fi
"$SDK_DIR/build-tools/$BUILD_TOOLS/jarsigner" -keystore "$SCRIPT_DIR/release.jks" \
  -storepass hypercharge -keypass hypercharge \
  "$OUT/unsigned.apk" hypercharge

echo "ZipAlign..."
"$SDK_DIR/build-tools/$BUILD_TOOLS/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/HyperChargingService.apk"

echo "✓ Build complete: $OUT/HyperChargingService.apk"

