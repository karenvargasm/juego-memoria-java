#!/usr/bin/env bash
# Compila (si hace falta) y ejecuta el juego.
set -euo pipefail
cd "$(dirname "$0")"
[ -f dist/MemoriaEstructuras.jar ] || ./compilar.sh
java -Dfile.encoding=UTF-8 -jar dist/MemoriaEstructuras.jar
