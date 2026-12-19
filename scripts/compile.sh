#!/usr/bin/env bash
# Compile seluruh sumber Java ke folder out/
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
rm -f sources.txt
echo "Compile selesai. File kelas ada di folder out/"
