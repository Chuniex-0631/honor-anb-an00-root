#!/usr/bin/env bash
set -euo pipefail

project=$(cd "$(dirname "$0")" && pwd)
out=${1:-"$project/out"}
mkdir -p "$out"
out=$(cd "$out" && pwd)
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME to the Android SDK directory}}
platform="$sdk/platforms/android-35/android.jar"
tools="$sdk/build-tools/35.0.0"
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
mkdir -p "$work/test" "$work/classes" "$work/dex"

javac -encoding UTF-8 -d "$work/test" "$project/src/VersionReport.java" "$project/test/VersionReportTest.java"
java -cp "$work/test" com.chuniex.anb.issue6.versioncheck.VersionReportTest
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$tools/core-lambda-stubs.jar:$platform" \
    -d "$work/classes" "$project/src/"*.java
jar cf "$work/checker.jar" -C "$work/classes" .
"$tools/d8" --min-api 30 --lib "$platform" --output "$work/dex" "$work/checker.jar"
"$tools/aapt2" link -I "$platform" --manifest "$project/AndroidManifest.xml" -o "$work/unsigned.apk"
zip -q -X -j "$work/unsigned.apk" "$work/dex/classes.dex"
"$tools/zipalign" -f 4 "$work/unsigned.apk" "$work/aligned.apk"

# Standalone, disposable test identity. It cannot update the production app.
export ISSUE6_KEY_PASS
ISSUE6_KEY_PASS=$(openssl rand -hex 24)
keytool -genkeypair -keystore "$work/checker.p12" -storetype PKCS12 -storepass:env ISSUE6_KEY_PASS \
    -alias issue6 -keyalg RSA -keysize 3072 -validity 3650 -dname "CN=ANB Issue 6 Read-only Checker"
name=ANB-Issue6-VersionCheck-0.1.apk
apk="$out/$name"
"$tools/apksigner" sign --ks "$work/checker.p12" --ks-key-alias issue6 \
    --ks-pass env:ISSUE6_KEY_PASS --v1-signing-enabled false --v2-signing-enabled true \
    --v3-signing-enabled true --v4-signing-enabled false --out "$apk" "$work/aligned.apk"
"$tools/apksigner" verify --verbose --print-certs "$apk" > "$out/apksigner.txt"
cat "$out/apksigner.txt"
"$tools/zipalign" -c 4 "$apk"
"$tools/aapt2" dump badging "$apk" > "$work/badging"
"$tools/aapt2" dump permissions "$apk" > "$work/permissions"
python3 - "$apk" "$work/badging" "$work/permissions" <<'PY'
from pathlib import Path
import sys
from zipfile import ZipFile

apk, badging_path, permissions_path = map(Path, sys.argv[1:])
badging = badging_path.read_text()
assert "package: name='com.chuniex.anb.issue6.versioncheck'" in badging, badging
assert "launchable-activity: name='com.chuniex.anb.issue6.versioncheck.CheckActivity'" in badging, badging
assert "uses-permission" not in permissions_path.read_text(), permissions_path.read_text()
with ZipFile(apk) as package:
    names = set(package.namelist())
    assert {"AndroidManifest.xml", "classes.dex"} <= names <= {
        "AndroidManifest.xml", "classes.dex", "resources.arsc"
    }, names
    assert package.testzip() is None
PY
(cd "$out" && sha256sum "$name" > SHA256SUMS.txt && cat SHA256SUMS.txt)
