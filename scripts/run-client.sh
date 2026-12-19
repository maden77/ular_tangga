#!/usr/bin/env bash
# Jalankan satu klien pemain.
# Pemakaian: ./run-client.sh [host] [port] [nama]
# Contoh:    ./run-client.sh localhost 8888 Andi
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
HOST="${1:-localhost}"
PORT="${2:-8888}"
if [ "$#" -ge 3 ]; then
  java -cp out ular.client.SnakeLadderClient "$HOST" "$PORT" "$3"
else
  java -cp out ular.client.SnakeLadderClient "$HOST" "$PORT"
fi
