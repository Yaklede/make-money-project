#!/usr/bin/env bash
# Usage: scripts/newapp.sh id.local.tools.datasaver "Data Saver Lite"
set -euo pipefail
PKG=${1:?package name required}
APPNAME=${2:?app name required}
SLUG=${PKG##*.}

SRC_DIR="apps/app-skeleton"
DST_DIR="apps/app-${SLUG}"

if [ ! -d "$SRC_DIR" ]; then
  echo "Skeleton not found at $SRC_DIR" >&2
  exit 1
fi

cp -r "$SRC_DIR" "$DST_DIR"

# Replace package and app strings
if command -v fd >/dev/null 2>&1; then
  fd -t f . "$DST_DIR" | xargs sed -i '' -e "s/id.local.tools.skeleton/${PKG}/g"
  fd -t f strings.xml "$DST_DIR" | xargs sed -i '' -e "s/Skeleton/${APPNAME}/g"
else
  # Fallback to ripgrep or find
  FILES=$(rg -l "." "$DST_DIR" 2>/dev/null || find "$DST_DIR" -type f)
  echo "$FILES" | xargs sed -i '' -e "s/id.local.tools.skeleton/${PKG}/g"
  echo "$FILES" | rg -l "strings.xml" | xargs sed -i '' -e "s/Skeleton/${APPNAME}/g"
fi

echo "Created app at $DST_DIR (package=$PKG, name=$APPNAME)"

