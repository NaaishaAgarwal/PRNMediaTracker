#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/scripts/java-env.sh"

mkdir -p out/resources
"$JAVAC_CMD" --module-path "$JAVAFX_LIB" --add-modules javafx.controls \
    -encoding UTF-8 -Xlint:all -d out \
    src/interfaces/*.java src/model/*.java src/structures/*.java \
    src/service/*.java src/gui/*.java src/mediaTracker/*.java
cp src/resources/styles.css out/resources/styles.css
echo "Build complete."
