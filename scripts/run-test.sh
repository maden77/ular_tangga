#!/usr/bin/env bash
# Uji otomatis mesin game: 2 dan 4 pemain sampai ada pemenang + cek chat lokal.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
java -cp out/ular-tangga.jar ular.test.AutomatedTest
