#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

echo "========================================================"
echo "  AmphibiCar 4WD - 1-Click NeoForge 1.21.1 JAR Builder"
echo "========================================================"

GRADLE_CMD="gradle"
if ! command -v gradle >/dev/null 2>&1; then
    GRADLE_DIR="$(pwd)/.gradle-local/gradle-8.10.2"
    GRADLE_CMD="$GRADLE_DIR/bin/gradle"
    if [ ! -x "$GRADLE_CMD" ]; then
        echo "[*] Downloading portable Gradle 8.10.2..."
        mkdir -p .gradle-local
        curl -fL "https://services.gradle.org/distributions/gradle-8.10.2-bin.zip" -o .gradle-local/gradle.zip
        unzip -q .gradle-local/gradle.zip -d .gradle-local
        rm -f .gradle-local/gradle.zip
    fi
fi

"$GRADLE_CMD" build --no-daemon

cp build/libs/amphibicar-neoforge-1.21.1-*.jar ./
echo ""
echo "SUCCESS! Drag-and-drop mod JAR copied to:"
ls -1 amphibicar-neoforge-1.21.1-*.jar
