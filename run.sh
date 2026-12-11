#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 --release 17 -d out src/main/java/kz/gumar/password/*.java
cp -R src/main/resources/. out/
if [ "${1:-}" = "cli" ]; then
  exec java -cp out kz.gumar.password.Main --cli
fi
exec java -cp out kz.gumar.password.Main
