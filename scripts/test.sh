#!/bin/sh
# Runs all JUnit tests. Run scripts/build.sh first.
cd "$(dirname "$0")/.."
exec java -jar lib/junit-platform-console-standalone-1.10.2.jar execute \
    --class-path out/production:out/test:lib/algs4.jar --scan-class-path out/test \
    --disable-banner --disable-ansi-colors --details-theme ascii "$@"
