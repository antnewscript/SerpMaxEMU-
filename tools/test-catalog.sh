#!/usr/bin/env sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
OUT="$ROOT/build/catalog-tests"
mkdir -p "$OUT"
javac -d "$OUT" \
    "$ROOT/app/src/main/java/dev/serpmaxemu/CatalogRules.java" \
    "$ROOT/app/src/test/java/dev/serpmaxemu/CatalogRulesTest.java"
java -cp "$OUT" dev.serpmaxemu.CatalogRulesTest
printf '%s\n' "Testes do catálogo aprovados."
