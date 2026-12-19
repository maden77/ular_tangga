#!/usr/bin/env bash
# Compile seluruh sumber Java ke folder out/.
# Bila JAVA_HOME diset, javac diambil dari sana; bila tidak, pakai javac PATH.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
if [ -n "${JAVA_HOME:-}" ]; then
  JC="$JAVA_HOME/bin/javac"
else
  JC="javac"
fi
mkdir -p out
find src -name "*.java" > sources.txt
"$JC" -encoding UTF-8 -d out @sources.txt
rm -f sources.txt
echo "Compile selesai. File kelas ada di folder out/"
