#!/bin/sh
# Starts the application. Run scripts/build.sh first.
cd "$(dirname "$0")/.."
exec java -cp out/production:lib/algs4.jar hospital.Main
