#!/usr/bin/env sh
# Small Gradle bootstrap so the source project can be opened without a preinstalled Gradle.
set -eu
VERSION="8.11.1"
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/eventmap-bootstrap"
DIST="$BASE/gradle-$VERSION"
if [ ! -x "$DIST/bin/gradle" ]; then
  mkdir -p "$BASE"
  ZIP="$BASE/gradle-$VERSION-bin.zip"
  if [ ! -f "$ZIP" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$ZIP" "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
    else
      echo "Install Gradle or curl/wget to bootstrap Gradle $VERSION." >&2
      exit 1
    fi
  fi
  unzip -q -o "$ZIP" -d "$BASE"
fi
exec "$DIST/bin/gradle" "$@"
