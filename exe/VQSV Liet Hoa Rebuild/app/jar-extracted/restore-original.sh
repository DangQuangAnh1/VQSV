#!/usr/bin/env bash
# Tra lai jar goc (truoc khi chinh sua) neu ./install-modded.sh da tung chay.

set -euo pipefail

GAME_APPDIR="/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app"
LIVE_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.jar"
BACKUP_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.jar.orig"

if [ ! -f "$BACKUP_JAR" ]; then
  echo "Khong co ban backup ($BACKUP_JAR) — co the ban chua chay install-modded.sh." >&2
  exit 1
fi

cp "$BACKUP_JAR" "$LIVE_JAR"
echo "==> Da khoi phuc jar goc: $LIVE_JAR"
