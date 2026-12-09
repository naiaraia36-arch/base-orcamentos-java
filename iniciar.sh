#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/web-classes
javac -encoding UTF-8 -d build/web-classes src/orcamentador/*.java
exec java -cp build/web-classes orcamentador.OrcamentoWeb "${1:-8083}"
