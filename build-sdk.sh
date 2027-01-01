#!/bin/bash
set -euo pipefail
: "${ANDROID_HOME:?Use the Android SDK}" "${COVE_STORE:?Set an absolute keystore path}" "${COVE_PASSWORD:?Set a signing password}"
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
sdk="$ANDROID_HOME/platforms/android-35/android.jar"
src=app/src/main
out=build/sdk
rm -rf "$out"
mkdir -p "$out"/{classes,generated,dex}
sed 's/<manifest /<manifest package="io.github.intensivefootcream.cove" /' "$src/AndroidManifest.xml" > "$out/AndroidManifest.xml"
aapt2 compile --dir "$src/res" -o "$out/res.zip"
mkdir -p "$out/assets"
cp docs/nature/v1/03-Country-rain.ogg docs/nature/v1/12-Sleeper-car.ogg "$out/assets/"
aapt2 link -A "$out/assets" -0 ogg -I "$sdk" --manifest "$out/AndroidManifest.xml" --min-sdk-version 29 --target-sdk-version 35 --version-code 7 --version-name 1.6 --java "$out/generated" -o "$out/core.apk" "$out/res.zip"
javac --release 8 -encoding UTF-8 -cp "$sdk" -d "$out/classes" $(find "$out/generated" "$src/java" -name '*.java')
d8 --release --min-api 29 --lib "$sdk" --output "$out/dex" $(find "$out/classes" -name '*.class')
zip -jq "$out/core.apk" "$out/dex/classes.dex"
zipalign -f 4 "$out/core.apk" "$out/aligned.apk"
apksigner sign --ks "$COVE_STORE" --ks-key-alias cove --ks-pass env:COVE_PASSWORD --out "$out/Cove.apk" "$out/aligned.apk"
apksigner verify --verbose --print-certs "$out/Cove.apk"
aapt2 dump badging "$out/Cove.apk"
