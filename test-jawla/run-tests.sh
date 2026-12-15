#!/bin/bash
# Headless harness for jawla: runs the app's storage, content, model, export and backup code on the JVM.
# Usage: test-jawla/run-tests.sh   (exit 0 = green)
set -e
PROJ="$(cd "$(dirname "$0")/.." && pwd)"
T="$PROJ/test-jawla"
export JAVA_HOME=/tmp/jdk17
JAVAC=$JAVA_HOME/bin/javac
JAVA=$JAVA_HOME/bin/java
JAR=/tmp/android-sdk/platforms/android-34/android.jar
SRC=$PROJ/src-jawla/com/hassan/jawla
OUT=$T/out

rm -rf "$OUT"
mkdir -p "$OUT/stubs" "$OUT/app" "$OUT/harness"

$JAVAC -encoding UTF-8 -d "$OUT/stubs" $(find "$T/stubs" -name '*.java')

$JAVAC -encoding UTF-8 --release 8 -nowarn -cp "$JAR:$T/lib/json.jar" -d "$OUT/app" \
  "$SRC/State.java" "$SRC/Content.java" "$SRC/Model.java" "$SRC/Ui.java" \
  "$SRC/Theme.java" "$SRC/Backup.java" "$SRC/Photos.java" "$SRC/Sessions.java" \
  "$SRC/Search.java" "$SRC/Report.java" "$SRC/PdfCheck.java" \
  "$SRC/Guard.java" "$SRC/Compare.java" "$SRC/Recur.java" "$SRC/Site.java" "$SRC/Recovery.java" "$SRC/Ratings.java" "$SRC/Analytics.java" "$SRC/Overlay.java" "$SRC/Command.java" "$SRC/Strings.java" "$SRC/Dests.java" "$SRC/Issues.java" "$SRC/Migrate.java" "$SRC/Capa.java" "$SRC/Intel.java" "$SRC/Scope.java" "$SRC/Clock.java" "$SRC/Audit.java" "$SRC/Summary.java"

$JAVAC -encoding UTF-8 -nowarn -cp "$OUT/stubs:$OUT/app:$T/lib/json.jar:$JAR" -d "$OUT/harness" \
  $(find "$T/src" -name '*.java')

# Stubs come first so they win over android.jar's throwing stubs; json.jar before android.jar.
set +e
$JAVA -Djawla.assets="$PROJ/assets-jawla" -cp \
  "$OUT/harness:$OUT/app:$OUT/stubs:$T/lib/json.jar:$JAR" com.hassan.jawla.Harness 2>&1 | tee "$T/last-run.log"
status=${PIPESTATUS[0]}
exit $status
