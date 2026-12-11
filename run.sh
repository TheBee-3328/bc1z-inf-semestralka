#!/usr/bin/env bash
# Zdroj (AI:W): vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

JAR_FILE="TheBee-Trading-Journal-1.0.0.jar"

if ! command -v java >/dev/null 2>&1; then
    echo "Chyba: Java 21+ nebola najdena v PATH. Nainstalujte prosim JDK/JRE 21+."
    exit 1
fi

if [ -f "$JAR_FILE" ]; then
    exec java -jar "$JAR_FILE"
fi

if [ -d "src" ]; then
    mkdir -p out
    javac -encoding UTF-8 -d out $(find src -name "*.java")
    exec java -cp out Main
fi

echo "Chyba: Nenasiel sa subor $JAR_FILE ani priecinok src/."
exit 1
