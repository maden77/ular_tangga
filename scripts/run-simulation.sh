#!/usr/bin/env bash
# Simulasi otomatis: server + 4 bot sampai ada pemenang, lalu cek chat tersiarkan.
# Pemakaian: ./run-simulation.sh [port]  (default 8899)
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
java -cp out ular.test.SimulateGame "${1:-8899}"
