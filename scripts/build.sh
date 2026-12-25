#!/bin/sh
# Compiles the application and the tests into out/.
set -e
cd "$(dirname "$0")/.."
rm -rf out
mkdir -p out/production out/test
javac --release 11 -Xlint:all -encoding UTF-8 -cp lib/algs4.jar -d out/production $(find src -name '*.java')
javac --release 11 -encoding UTF-8 -cp "out/production:lib/*" -d out/test $(find test -name '*.java')
echo "Build successful."
