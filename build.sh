#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if ! ls lib/sqlite-jdbc-*.jar >/dev/null 2>&1; then
    echo "Driver SQLite tidak ditemukan di lib/."
    echo "Unduh sqlite-jdbc dari Maven Central lalu simpan ke folder lib/."
    exit 1
fi

mkdir -p out
find src -name "*.java" -print0 | xargs -0 javac -encoding UTF-8 -d out

echo "Build selesai: out/"
