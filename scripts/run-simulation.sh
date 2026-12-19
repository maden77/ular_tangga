#!/usr/bin/env bash
# Simulasi otomatis: server + bot (2-4 pemain) sampai ada pemenang, lalu cek chat tersiarkan.
# Pemakaian: ./run-simulation.sh [port] [jumlah-pemain]   (default 8899, 4)
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; else JAVA="java"; fi
"$JAVA" -cp out ular.test.SimulateGame "${1:-8899}" "${2:-4}"
