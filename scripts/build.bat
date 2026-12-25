@echo off
rem Compiles the application and the tests into out\.
cd /d "%~dp0.."
if exist out rmdir /s /q out
mkdir out\production out\test
rem javac needs forward slashes inside an argument file.
powershell -NoProfile -Command "Get-ChildItem src -Recurse -Filter *.java | Resolve-Path -Relative | ForEach-Object { $_ -replace '\\','/' } | Set-Content -Encoding ascii out\sources.txt"
powershell -NoProfile -Command "Get-ChildItem test -Recurse -Filter *.java | Resolve-Path -Relative | ForEach-Object { $_ -replace '\\','/' } | Set-Content -Encoding ascii out\tests.txt"
javac --release 11 -encoding UTF-8 -cp lib\algs4.jar -d out\production @out\sources.txt || exit /b 1
javac --release 11 -encoding UTF-8 -cp "out\production;lib\*" -d out\test @out\tests.txt || exit /b 1
echo Build successful.
