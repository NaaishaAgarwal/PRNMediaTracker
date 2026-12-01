#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/scripts/java-env.sh"
./build.sh
exec "$JAVA_CMD" --module-path "$JAVAFX_LIB" --add-modules javafx.controls \
    --enable-native-access=javafx.graphics -cp out mediaTracker.Main "$@"
