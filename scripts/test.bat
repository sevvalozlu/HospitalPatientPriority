@echo off
rem Runs all JUnit tests. Run scripts\build.bat first.
cd /d "%~dp0.."
java -jar lib\junit-platform-console-standalone-1.10.2.jar execute --class-path out\production;out\test;lib\algs4.jar --scan-class-path out\test --disable-banner --disable-ansi-colors --details-theme ascii
