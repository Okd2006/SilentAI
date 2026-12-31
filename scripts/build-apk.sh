#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
: "${SDK:?Set ANDROID_SDK_ROOT to Android SDK directory}"
PLATFORM="${ANDROID_PLATFORM_JAR:-$SDK/platforms/android-35/android.jar}"
BT="${ANDROID_BUILD_TOOLS:-$SDK/build-tools/35.0.0}"
mkdir -p build/manual app/build/outputs/apk/debug
OUT="$(pwd)/build/manual"
rm -rf "$OUT/classes" "$OUT/dex" "$OUT/res.zip"
mkdir -p "$OUT/classes" "$OUT/dex"
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"
sed 's/<manifest /<manifest package="com.silentai.app" /' app/src/main/AndroidManifest.xml > "$OUT/AndroidManifest.xml"
"$BT/aapt2" link -I "$PLATFORM" --manifest "$OUT/AndroidManifest.xml" --min-sdk-version 29 --target-sdk-version 35 --version-code 4 --version-name 0.4.0 -o "$OUT/base.apk" "$OUT/res.zip"
if [ -n "${ECJ_JAR:-}" ]; then
 java -jar "$ECJ_JAR" -17 -classpath "${ANDROID_COMPILE_JAR:-$PLATFORM}" -d "$OUT/classes" $(find app/src/main/java -name '*.java')
else
 javac --release 17 -classpath "$PLATFORM" -d "$OUT/classes" $(find app/src/main/java -name '*.java')
fi
"$BT/d8" --lib "$PLATFORM" --min-api 29 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
(cd "$OUT/dex" && zip -q "$OUT/base.apk" classes.dex)
"$BT/zipalign" -f 4 "$OUT/base.apk" "$OUT/aligned.apk"
KEY="${SILENTAI_SIGNING_KEY:-$HOME/.android/debug.keystore}"
mkdir -p "$(dirname "$KEY")"
if [ ! -f "$KEY" ]; then keytool -genkeypair -keystore "$KEY" -storepass android -keypass android -alias androiddebugkey -dname 'CN=Android Debug,O=Android,C=US' -keyalg RSA -keysize 2048 -validity 10000; fi
"$BT/apksigner" sign --ks "$KEY" --ks-pass pass:android --key-pass pass:android --out app/build/outputs/apk/debug/SilentAI.apk "$OUT/aligned.apk"
"$BT/apksigner" verify app/build/outputs/apk/debug/SilentAI.apk
