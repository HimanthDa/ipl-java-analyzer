#!/bin/bash
# IPL Stats Analyzer - compile and run (Linux / Mac).
# Requires Java 17 or newer (javac and java on your PATH).
# Usage:
#   ./run.sh            - interactive menu
#   ./run.sh --all      - print every report and exit
set -e
cd "$(dirname "$0")"

echo "Compiling..."
mkdir -p out
javac -d out $(find src -name "*.java")

echo "Running..."
java -cp out com.ipl.Main "$@"
