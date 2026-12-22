#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

./build.sh

JAVA_OPTS="-Dawt.useSystemAAFontSettings=on -Dswing.aatext=true -Dsun.java2d.uiScale=1.25"

# Opsi ini baru dikenal JDK 17+, jadi dicek dulu agar tetap jalan di JDK 11.
NATIVE_OPTS=""
if java --enable-native-access=ALL-UNNAMED -version >/dev/null 2>&1; then
    NATIVE_OPTS="--enable-native-access=ALL-UNNAMED"
fi

echo "Menjalankan aplikasi..."
java $JAVA_OPTS $NATIVE_OPTS -cp "out:lib/*" sportcenter.Main
