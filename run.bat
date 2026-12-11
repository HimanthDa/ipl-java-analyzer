@echo off
REM IPL Stats Analyzer - compile and run (Windows).
REM Requires Java 17 or newer (javac and java on your PATH).
REM Usage:
REM   run.bat            - interactive menu
REM   run.bat --all      - print every report and exit
cd /d "%~dp0"

echo Compiling...
if not exist out mkdir out
setlocal EnableDelayedExpansion
set "JAVA_FILES="
for /r src %%f in (*.java) do set "JAVA_FILES=!JAVA_FILES! "%%f""
javac -d out !JAVA_FILES!
endlocal

echo Running...
java -cp out com.ipl.Main %*
