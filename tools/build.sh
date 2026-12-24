#!/usr/bin/env bash
# Build APK Kalkulator Jawa tanpa Gradle (aapt2 + javac + d8 + zipalign + apksigner)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

SDK="${ANDROID_HOME:-/opt/android-sdk}"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-34/android.jar"

APP="app/src/main"
BUILD="build"
OUT="dist"
PKG="com.kalkulatorjawa.app"
APK_NAME="KalkulatorJawa-v1.0.apk"

rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$OUT"

echo "[1/7] Kompilasi resource (aapt2 compile)"
"$BT/aapt2" compile --dir "$APP/res" -o "$BUILD/res.zip"

echo "[2/7] Link resource & manifest (aapt2 link)"
"$BT/aapt2" link \
  -o "$BUILD/base.apk" \
  -I "$PLATFORM" \
  --manifest "$APP/AndroidManifest.xml" \
  -R "$BUILD/res.zip" \
  --java "$BUILD/gen" \
  --min-sdk-version 21 \
  --target-sdk-version 34 \
  --version-code 1 \
  --version-name 1.0 \
  --auto-add-overlay

echo "[3/7] Kompilasi Java (javac)"
find "$APP/java" "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
javac -source 8 -target 8 -Xlint:-options \
  -classpath "$PLATFORM" \
  -d "$BUILD/classes" \
  @"$BUILD/sources.txt"

echo "[4/7] Konversi bytecode ke DEX (d8)"
(cd "$BUILD/classes" && jar cf "$ROOT/$BUILD/classes.jar" .)
"$BT/d8" --release --lib "$PLATFORM" --min-api 21 \
  --output "$BUILD/dex" "$BUILD/classes.jar"

echo "[5/7] Gabung DEX ke APK"
cp "$BUILD/base.apk" "$BUILD/unsigned.apk"
(cd "$BUILD/dex" && zip -q -j "$ROOT/$BUILD/unsigned.apk" classes.dex)

echo "[6/7] Zipalign"
"$BT/zipalign" -p -f 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"

echo "[7/7] Tanda tangani APK (apksigner)"
KS="$ROOT/keystore/release.keystore"
if [ ! -f "$KS" ]; then
  mkdir -p "$ROOT/keystore"
  keytool -genkeypair -v \
    -keystore "$KS" -storepass kalkulatorjawa -keypass kalkulatorjawa \
    -alias kalkulatorjawa -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Kalkulator Jawa, OU=Personal, O=Akmal, L=Indonesia, C=ID" >/dev/null 2>&1
fi
"$BT/apksigner" sign \
  --ks "$KS" --ks-pass pass:kalkulatorjawa --key-pass pass:kalkulatorjawa \
  --ks-key-alias kalkulatorjawa \
  --v1-signing-enabled true --v2-signing-enabled true \
  --out "$OUT/$APK_NAME" "$BUILD/aligned.apk"

"$BT/apksigner" verify --verbose "$OUT/$APK_NAME" | head -6
echo "APK selesai: $OUT/$APK_NAME ($(du -h "$OUT/$APK_NAME" | cut -f1))"
