#!/usr/bin/env bash
set -euo pipefail
ROOT="$HOME/workspace/k-board-app"
export PATH="$HOME/workspace/jdk17/bin:$PATH"
AJAR="$HOME/workspace/android-sdk/platforms/android-34/android.jar"
M2="$HOME/workspace/goldledger-bd/.robo-cache/m2"
DEPS="$HOME/workspace/goldledger-bd/.robo-cache/deps-android"
AAR="$HOME/workspace/goldledger-bd/.robo-cache/aarclasses"
echo "=== JVM harness ==="
mkdir -p "$ROOT/.build/jvm-test"
javac -encoding UTF-8 -d "$ROOT/.build/jvm-test" \
  "$ROOT/app/src/main/java/com/krishna/kboard/Core.java" \
  "$ROOT/app/src/main/java/com/krishna/kboard/Words.java" \
  "$ROOT/app/src/main/java/com/krishna/kboard/UpdateCheck.java" \
  "$ROOT/app/src/test/java/com/krishna/kboard/TestMain.java"
java -Dfile.encoding=UTF-8 -cp "$ROOT/.build/jvm-test" com.krishna.kboard.TestMain
echo "=== Robolectric ==="
BUILD_DIR=$(ls -d "$ROOT"/.build/build* | sort -V | tail -1)
echo "using $BUILD_DIR"
CP=$(find "$M2" -name '*.jar' | tr '\n' ':')
CP="$CP$(find "$AAR" -name 'classes.jar' | tr '\n' ':')"
mkdir -p "$ROOT/.build/test-classes"
javac -encoding UTF-8 -cp "$AJAR:$BUILD_DIR/classes:$CP" \
  -d "$ROOT/.build/test-classes" \
  "$ROOT/app/src/test/java/com/krishna/kboard/RenderTest.java"
java --add-opens java.base/java.io=ALL-UNNAMED \
  --add-opens java.base/java.lang=ALL-UNNAMED \
  --add-opens java.base/java.util=ALL-UNNAMED \
  -Drobolectric.offline=true -Drobolectric.dependency.dir="$DEPS" \
  -cp "$ROOT/.build/test-classes:$BUILD_DIR/classes:$AJAR:$CP" \
  org.junit.runner.JUnitCore com.krishna.kboard.RenderTest
