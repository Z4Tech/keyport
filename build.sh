#!/bin/bash
set -eu
cd "$(dirname "$0")"
BT=${BT:-../android-14}
JAR=${JAR:-../android-34/android.jar}
ECJ=${ECJ:-../ecj.jar}
mkdir -p out/classes
"$BT/aapt2" compile --dir res -o out/res.zip
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -o out/base.apk out/res.zip
java -jar "$ECJ" -1.8 -encoding UTF-8 -proc:none -bootclasspath "$JAR:$BT/core-lambda-stubs.jar" -d out/classes src/*.java
"$BT/d8" --min-api 23 --lib "$JAR" --output out out/classes/local/keyport/tv/*.class
(cd out && zip -q base.apk classes.dex)
"$BT/zipalign" -f 4 out/base.apk out/aligned.apk
if [ ! -e signing.p12 ]; then
 keytool -genkeypair -alias keyport -keyalg RSA -keysize 3072 -keystore signing.p12 -validity 10000 -storepass:env KS_PASS -dname "CN=KeyPort"
fi
"$BT/apksigner" sign --ks signing.p12 --ks-pass env:KS_PASS --out ../KeyPort-v3.2.apk out/aligned.apk
"$BT/apksigner" verify --verbose ../KeyPort-v3.2.apk
