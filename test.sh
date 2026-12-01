#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/scripts/java-env.sh"
./build.sh

# The repository already uses the JUnit Platform Console Standalone jar.
if [[ -z "${JUNIT_JAR:-}" ]]; then
    for candidate in lib/junit-platform-console-standalone-*.jar; do
        [[ -f "$candidate" ]] && JUNIT_JAR="$candidate"
    done
fi
if [[ ! -f "${JUNIT_JAR:-}" ]]; then
    echo 'Put a JUnit Platform Console Standalone jar in lib/, or set JUNIT_JAR to its path.' >&2
    exit 1
fi
mkdir -p build/test-classes
"$JAVAC_CMD" --module-path "$JAVAFX_LIB" --add-modules javafx.controls \
    -encoding UTF-8 -Xlint:all -cp "out:$JUNIT_JAR" -d build/test-classes src/test/*.java
exec "$JAVA_CMD" --module-path "$JAVAFX_LIB" --add-modules javafx.controls \
    --enable-native-access=javafx.graphics -jar "$JUNIT_JAR" execute \
    --class-path out:build/test-classes --scan-class-path --fail-if-no-tests "$@"
