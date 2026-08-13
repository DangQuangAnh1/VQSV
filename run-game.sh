#!/usr/bin/env bash
# Mo game bang JDK native (KHONG dung Wine/.exe — Wine 5.0 tren may nay bi loi
# vong lap vo han khi load winex11.drv, xem GHI_CHU_MOD.md).
# Uu tien chay ban da vá (vqsv-liet-hoa-rebuild.modded.jar) neu co, khong thi
# chay ban jar goc.

set -euo pipefail

GAME_DIR="/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild"
GAME_APPDIR="$GAME_DIR/app"
MODDED_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.modded.jar"
ORIGINAL_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.jar"
JAVA_BIN="$HOME/.jdks/jdk-26.0.2+10/bin/java"

if [ -f "$MODDED_JAR" ]; then
  JAR="$MODDED_JAR"
else
  JAR="$ORIGINAL_JAR"
fi

echo "==> Chay: $JAR"
cd "$GAME_DIR"
exec "$JAVA_BIN" "-Dvqsv.modules=$GAME_APPDIR/modules" -cp "$JAR" vqsv.Main
