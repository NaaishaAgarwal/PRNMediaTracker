#!/usr/bin/env bash
# Shared setup for build.sh, run.sh, and test.sh. Source this file, do not run it.
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_DIR"

JAVA_CMD=java
JAVAC_CMD=javac
if [[ -n "${JAVA_HOME:-}" ]]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
    JAVAC_CMD="$JAVA_HOME/bin/javac"
fi
if ! command -v "$JAVA_CMD" >/dev/null || ! command -v "$JAVAC_CMD" >/dev/null; then
    echo "Install a JDK compatible with your JavaFX SDK, then check JAVA_HOME and PATH." >&2
    exit 1
fi

JAVAFX_LIB=""
if [[ -n "${JAVAFX_HOME:-}" ]]; then
    # Accept either the SDK directory or its lib directory.
    JAVAFX_LIB="$JAVAFX_HOME/lib"
    [[ -f "$JAVAFX_HOME/javafx.controls.jar" ]] && JAVAFX_LIB="$JAVAFX_HOME"
else
    # Find the SDK in the project's or user's usual JavaLibraries folder.
    for candidate in "$PROJECT_DIR"/javafx-sdk*/lib "$HOME"/JavaLibraries/javafx-sdk*/lib; do
        if [[ -f "$candidate/javafx.controls.jar" ]]; then
            JAVAFX_LIB="$candidate"
        fi
    done
fi
if [[ ! -f "$JAVAFX_LIB/javafx.controls.jar" ]]; then
    echo 'JavaFX SDK not found. Set JAVAFX_HOME to your extracted JavaFX SDK folder.' >&2
    echo 'Example: export JAVAFX_HOME="/path/to/javafx-sdk"' >&2
    exit 1
fi

# Resolve relative SDK locations before passing them to child scripts or the IDE link.
JAVAFX_LIB="$(cd "$JAVAFX_LIB" && pwd -P)"

export JAVAFX_HOME="$JAVAFX_LIB"
