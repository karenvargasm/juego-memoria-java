#!/usr/bin/env bash
# Compila el proyecto y genera dist/MemoriaEstructuras.jar (ejecutable).
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out/main dist && mkdir -p out/main dist
javac --release 11 -encoding UTF-8 -d out/main $(find src/main -name '*.java')
printf 'Main-Class: memoria.Main\n' > out/manifest.txt
jar cfm dist/MemoriaEstructuras.jar out/manifest.txt -C out/main .
echo "Listo: dist/MemoriaEstructuras.jar"
