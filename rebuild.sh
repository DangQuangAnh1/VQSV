#!/usr/bin/env bash
# Build lai 1 hoac nhieu class da sua trong java-src/ va vá vào 1 ban copy cua jar goc.
# KHÔNG bao gio ghi de len jar goc (vqsv-liet-hoa-rebuild.jar).
#
# Cach dung:
#   ./rebuild.sh vqsv/battle/BattleActionEngine.java vqsv/game/BlcC1Runtime.java
#
# Yeu cau: JDK 26 (dung ban engine goc dung de build, class file version 70).
#          Jar goc dung nhieu class version 70 lam classpath khi compile, nen
#          JDK cu hon (21, 17...) se bao loi "wrong class file version" khi
#          resolve cac class khong doi trong jar. Da cai san o ~/.jdks/jdk-26.0.2+10.

set -euo pipefail

# Script nay nam o goc VQSV_FIX_2.7/, tach rieng voi jar-extracted/ (noi chua
# java-src va cac file da giai nen). Ca 2 duong dan sau deu tuyet doi, khong
# phu thuoc vi tri script hay thu muc dang chay.
JAR_EXTRACTED_DIR="/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app/jar-extracted"
GAME_APPDIR="/home/bss/Atk/VQSV_FIX_2.7/exe/VQSV Liet Hoa Rebuild/app"
ORIGINAL_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.jar"
MODDED_JAR="$GAME_APPDIR/vqsv-liet-hoa-rebuild.modded.jar"
SRC_ROOT="$JAR_EXTRACTED_DIR/java-src"
OUT_DIR="$JAR_EXTRACTED_DIR/build-out"
JAVAC="${JAVAC:-$HOME/.jdks/jdk-26.0.2+10/bin/javac}"
JAR_TOOL="${JAR_TOOL:-$HOME/.jdks/jdk-26.0.2+10/bin/jar}"

if [ "$#" -eq 0 ]; then
  echo "Dung: $0 <duong-dan-tuong-doi-trong-java-src> [file2.java ...]" >&2
  echo "Vi du: $0 vqsv/battle/BattleActionEngine.java" >&2
  exit 1
fi

if [ ! -f "$MODDED_JAR" ]; then
  echo "==> Tao ban copy jar de vá (giu nguyen jar goc): $MODDED_JAR"
  cp "$ORIGINAL_JAR" "$MODDED_JAR"
fi

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

FILES=()
for f in "$@"; do
  FILES+=("$SRC_ROOT/$f")
done

echo "==> Compile bang: $JAVAC (classpath = jar goc, de resolve cac class khong doi)"
"$JAVAC" -encoding UTF-8 -cp "$ORIGINAL_JAR" -d "$OUT_DIR" "${FILES[@]}"

echo "==> Cac class sinh ra:"
find "$OUT_DIR" -name "*.class"

echo "==> Vá vao ban jar da modd: $MODDED_JAR"
( cd "$OUT_DIR" && "$JAR_TOOL" --update --file="$MODDED_JAR" $(find . -name "*.class" | sed 's#^\./##') )

echo
echo "XONG. Jar da vá: $MODDED_JAR"
echo "Neu ban sua 1 trong cac file bi ClientIntegrityGuard kiem tra hash"
echo "(xem vqsv/integrity/ClientIntegrityGuard.java), nho tinh lai SHA-256"
echo "va cap nhat TRUSTED_ENTRIES roi compile lai chinh class do truoc khi vá."
echo
echo "Buoc tiep theo de MO GAME voi ban da sua:"
echo "  $JAR_EXTRACTED_DIR/install-modded.sh"
echo "  (sao jar vá vao dung cho game, backup ban goc)"
echo "Sau do chay 'VQSV Liet Hoa Rebuild.exe' o may Windows nhu binh thuong."
