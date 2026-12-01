#!/usr/bin/env bash
# Generate documentation for every production class, including private members.
set -euo pipefail
source "$(dirname "$0")/scripts/java-env.sh"
./build.sh
JAVADOC_CMD=javadoc
if [[ -n "${JAVA_HOME:-}" ]]; then
    JAVADOC_CMD="$JAVA_HOME/bin/javadoc"
fi
"$JAVADOC_CMD" -quiet -private -Xdoclint:all -Werror \
    --module-path "$JAVAFX_LIB" --add-modules javafx.controls -encoding UTF-8 \
    -d build/javadoc src/interfaces/*.java src/model/*.java src/structures/*.java \
    src/service/*.java src/gui/*.java src/mediaTracker/*.java
echo 'Javadocs generated: build/javadoc/index.html'
