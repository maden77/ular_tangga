#!/usr/bin/env bash
# Jalankan satu klien pemain.
# Pemakaian: ./run-client.sh [host] [port] [nama]
# Contoh:    ./run-client.sh localhost 8888 Andi
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; else JAVA="java"; fi
HOST="${1:-localhost}"
PORT="${2:-8888}"
if [ "$#" -ge 3 ]; then
  "$JAVA" -cp out ular.client.SnakeLadderClient "$HOST" "$PORT" "$3"
else
  "$JAVA" -cp out ular.client.SnakeLadderClient "$HOST" "$PORT"
fi
