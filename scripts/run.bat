@echo off
rem Starts the application. Run scripts\build.bat first.
cd /d "%~dp0.."
java -cp out\production;lib\algs4.jar hospital.Main
