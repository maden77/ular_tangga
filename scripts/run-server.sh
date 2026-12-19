#!/usr/bin/env bash
# Jalankan server Ular Tangga. Pemakaian: ./run-server.sh [port]  (default 8888)
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
java -cp out ular.server.SnakeLadderServer "${1:-8888}"
