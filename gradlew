#!/usr/bin/env sh
# Lightweight Gradle bootstrap for this project. It downloads the pinned Gradle
# distribution once, then delegates all arguments to that Gradle installation.
set -eu
GRADLE_VERSION="8.7"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
DIST_DIR="$GRADLE_USER_HOME/kn-distributions/gradle-$GRADLE_VERSION"
GRADLE_BIN="$DIST_DIR/bin/gradle"
if [ ! -x "$GRADLE_BIN" ]; then
  command -v curl >/dev/null 2>&1 || { echo "curl is required to download Gradle." >&2; exit 1; }
  command -v unzip >/dev/null 2>&1 || { echo "unzip is required to extract Gradle." >&2; exit 1; }
  mkdir -p "$(dirname "$DIST_DIR")"
  TMP_DIR="$(mktemp -d)"
  trap 'rm -rf "$TMP_DIR"' EXIT HUP INT TERM
  echo "Downloading Gradle $GRADLE_VERSION..."
  curl -fL --retry 3 "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$TMP_DIR/gradle.zip"
  unzip -q "$TMP_DIR/gradle.zip" -d "$TMP_DIR"
  rm -rf "$DIST_DIR"
  mv "$TMP_DIR/gradle-$GRADLE_VERSION" "$DIST_DIR"
fi
exec "$GRADLE_BIN" "$@"
