#!/usr/bin/env bash
# Cai ban jar da vá (vqsv-liet-hoa-rebuild.modded.jar) vao dung vi tri game doc,
# de chay "VQSV Liet Hoa Rebuild.exe" (hoac run.bat) se dung ngay ban da sua.
# Jar goc duoc backup thanh vqsv-liet-hoa-rebuild.jar.orig (chi backup 1 lan dau).
# Chay lai duoc nhieu lan, moi lan se ghi de ban .jar dang chay (khong dong lai .orig).

set -euo pipefail

GAME_APPDIR="/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app"
LIVE_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.jar"
BACKUP_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.jar.orig"
MODDED_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.modded.jar"

if [ ! -f "$MODDED_JAR" ]; then
  echo "Khong thay $MODDED_JAR — chay ./rebuild.sh truoc de tao ban vá." >&2
  exit 1
fi

if [ ! -f "$BACKUP_JAR" ]; then
  echo "==> Backup ban goc lan dau: $BACKUP_JAR"
  cp "$LIVE_JAR" "$BACKUP_JAR"
fi

cp "$MODDED_JAR" "$LIVE_JAR"
echo "==> Da cai ban vá vao: $LIVE_JAR"
echo "    Chay 'VQSV Liet Hoa Rebuild.exe' o Windows de test."
echo "    Muon tra lai ban goc: ./restore-original.sh"
