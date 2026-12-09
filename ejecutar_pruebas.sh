#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out/test && mkdir -p out/test
javac --release 11 -encoding UTF-8 -d out/test $(find src/main src/test -name '*.java')
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out/test memoria.EjecutarPruebas
