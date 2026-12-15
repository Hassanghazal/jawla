#!/bin/bash
# Builds jawla (com.hassan.jawla) - inspection checklist. Same keystore as the other apps.
set -e
PROJ="$(cd "$(dirname "$0")" && pwd)"

# Gate: no APK gets packaged unless the JVM harness is green (test-jawla/run-tests.sh).
if [ "${SKIP_TESTS:-0}" != "1" ]; then
  echo "== harness =="
  if ! "$PROJ/test-jawla/run-tests.sh" > /tmp/jawla-harness.log 2>&1; then
    echo "harness FAILED - no APK built. Last lines:"
    tail -25 /tmp/jawla-harness.log
    exit 1
  fi
  grep -E "^checks:" /tmp/jawla-harness.log
fi
# Gate: no screen may lose its own words. The inventory is a diff against a reviewed baseline, so a
# redesign that quietly drops text off a screen stops the build instead of reaching the plant.
echo "== screen inventory =="
if ! python3 "$PROJ/tools/screen-inventory.py" --check "$PROJ/src-jawla/com/hassan/jawla"; then
  echo "screen inventory FAILED - a screen lost text. No APK built."
  exit 1
fi

# Gate: an activity that still carries Arabic text of its own cannot ship. The migration to the string
# table runs file by file; this gate keeps the finished files finished and refuses a new screen written
# with hardcoded Arabic. The pending count is printed on every build and may only shrink.
echo "== strings gate =="
if ! python3 "$PROJ/tools/strings-gate.py" "$PROJ/src-jawla/com/hassan/jawla"; then
  echo "strings gate FAILED - a screen carries hardcoded Arabic. No APK built."
  exit 1
fi

# Gate: the content files must be whole before anything is built from them.
echo "== content gate =="
if ! python3 "$PROJ/validate-content.py"; then
  echo "content gate FAILED - no APK built."
  exit 1
fi

export JAVA_HOME=/tmp/jdk17
export PATH=$JAVA_HOME/bin:$PATH
export ANDROID_HOME=/tmp/android-sdk
BT=$ANDROID_HOME/build-tools/34.0.0
JAR=$ANDROID_HOME/platforms/android-34/android.jar
APP=jawla; PKG=com.hassan.jawla; LABEL="جولة"
B=$PROJ/build/$APP
rm -rf $B
mkdir -p $B/res $B/gen $B/classes $B/dex
cp $PROJ/AndroidManifest-jawla.xml $B/AndroidManifest.xml
cp -r $PROJ/res-jawla/. $B/res/
VC=$(( $(cat $PROJ/vc-jawla.txt 2>/dev/null || echo 699) + 1 ))
TAG="$(date +%Y.%m.%d)-$VC"
LRI=$'\u2066'; PDI=$'\u2069'
cat > $B/res/values/strings.xml <<XML
<?xml version="1.0" encoding="utf-8"?>
<resources>
  <string name="app_name">$LABEL</string>
  <string name="build_tag">بناء جولة · ${LRI}${TAG}${PDI}</string>
  <string name="build_tag_short">${LRI}${TAG}${PDI}</string>
</resources>
XML
$BT/aapt2 compile --dir $B/res -o $B/res.zip
$BT/aapt2 link -o $B/app-unaligned.apk -I $JAR --manifest $B/AndroidManifest.xml --java $B/gen \
  -A $PROJ/assets-jawla \
  --rename-manifest-package $PKG --min-sdk-version 26 --target-sdk-version 34 \
  --replace-version --version-code $VC --version-name "1.0.$VC" $B/res.zip
javac -encoding UTF-8 --release 8 -cp $JAR -d $B/classes $B/gen/com/hassan/jawla/R.java $PROJ/src-jawla/com/hassan/jawla/*.java
$BT/d8 --release --min-api 26 --lib $JAR --output $B/dex $(find $B/classes -name '*.class')
(cd $B/dex && zip -qj $B/app-unaligned.apk classes.dex)
$BT/zipalign -f 4 $B/app-unaligned.apk $B/app-aligned.apk
mkdir -p $PROJ/out
# Signing: keystore path and both passwords come from the environment (see docs-jawla/DELIVERY-772.md).
KS="${JAWLA_KEYSTORE:-$PROJ/keystore.jks}"
: "${JAWLA_KS_PASS:?JAWLA_KS_PASS is not set - export the keystore password before signing}"
: "${JAWLA_KEY_PASS:?JAWLA_KEY_PASS is not set - export the key password before signing}"
$BT/apksigner sign --ks "$KS" --ks-pass env:JAWLA_KS_PASS --key-pass env:JAWLA_KEY_PASS --out $PROJ/out/$APP.apk $B/app-aligned.apk
$BT/apksigner verify $PROJ/out/$APP.apk
echo $VC > $PROJ/vc-jawla.txt
echo "== $APP OK vc=$VC tag=$TAG =="
