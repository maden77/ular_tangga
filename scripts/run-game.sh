#!/usr/bin/env bash
# Mainkan versi console (lokal, 2-4 pemain bergiliran, ada chat lokal).
# Pemakaian: ./run-game.sh
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
java -cp out/ular-tangga.jar ular.cli.ConsoleGame
