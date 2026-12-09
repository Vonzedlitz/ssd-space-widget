#!/usr/bin/env bash
# Minimal Android widget build: no Gradle. Uses aapt2 + javac + d8 + apksigner directly.
set -euo pipefail

SDK=~/android-sdk
BT=$SDK/build-tools/34.0.0
PLATFORM=$SDK/platforms/android-34/android.jar
APP=~/android-widget
BUILD=$APP/build

cd "$APP"
rm -rf "$BUILD" && mkdir -p "$BUILD"/{compiled,classes,dex,gen}

# 1. Compile + link resources, generate R.java, produce base APK
"$BT/aapt2" compile --dir res -o "$BUILD/res.zip"
"$BT/aapt2" link -o "$BUILD/base.apk" -I "$PLATFORM" \
    --manifest AndroidManifest.xml "$BUILD/res.zip" \
    --java "$BUILD/gen" \
    --min-sdk-version 26 --target-sdk-version 34 --version-code 4 --version-name 1.3

# 2. Compile Java (release 11 bytecode; d8-friendly)
javac -source 17 -target 17 -classpath "$PLATFORM" -d "$BUILD/classes" \
    "$BUILD/gen/dev/mike/ssdwidget/R.java" \
    src/dev/mike/ssdwidget/StorageWidget.java

# 3. Dex
"$BT/d8" --release --min-api 26 --lib "$PLATFORM" \
    --output "$BUILD/dex" $(find "$BUILD/classes" -name '*.class')

# 4. Inject dex into APK
cp "$BUILD/base.apk" "$BUILD/app-unsigned.apk"
cd "$BUILD/dex" && zip -qX "$BUILD/app-unsigned.apk" classes.dex && cd "$BUILD"

# 5. Align + sign with a throwaway debug key
"$BT/zipalign" -f 4 app-unsigned.apk app-aligned.apk
if [ ! -f "$APP/debug.keystore" ]; then
    keytool -genkeypair -keystore "$APP/debug.keystore" \
        -storepass android -keypass android -alias androiddebugkey \
        -dname "CN=Android Debug,O=Android,C=US" \
        -keyalg RSA -keysize 2048 -validity 10000 2>/dev/null
fi
"$BT/apksigner" sign --ks "$APP/debug.keystore" --ks-pass pass:android \
    --key-pass pass:android --ks-key-alias androiddebugkey \
    --out "$APP/SSD-Space-widget.apk" app-aligned.apk

"$BT/apksigner" verify --print-certs "$APP/SSD-Space-widget.apk" | head -2
ls -lh "$APP/SSD-Space-widget.apk"