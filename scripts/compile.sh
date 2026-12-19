#!/usr/bin/env bash
# Compile seluruh sumber Kotlin menjadi satu fat jar (stdlib Kotlin disertakan).
# Pakai kotlinc dari PATH, atau dari $KOTLINC (mis. $HOME/tools/kotlinc/bin/kotlinc).
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
KOTLINC_BIN="${KOTLINC:-kotlinc}"
mkdir -p out
find src/main/kotlin src/test/kotlin -name "*.kt" > sources.txt
"$KOTLINC_BIN" -include-runtime -d out/ular-tangga.jar @sources.txt
rm -f sources.txt
echo "Compile selesai: out/ular-tangga.jar"
