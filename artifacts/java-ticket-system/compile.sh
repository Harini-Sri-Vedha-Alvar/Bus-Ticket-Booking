#!/bin/bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$PROJECT_DIR/src/main/java"
OUT_DIR="$PROJECT_DIR/out"
MAIN_CLASS="com.ticketsystem.Main"

echo "Compiling Java sources..."
mkdir -p "$OUT_DIR"
find "$SRC_DIR" -name "*.java" > "$PROJECT_DIR/sources.txt"
javac -d "$OUT_DIR" @"$PROJECT_DIR/sources.txt"
echo "Compilation successful!"

echo "Creating JAR..."
cd "$OUT_DIR"
jar cfe "$PROJECT_DIR/BusTicketSystem.jar" "$MAIN_CLASS" .
cd "$PROJECT_DIR"
echo "JAR created: BusTicketSystem.jar"

rm -f "$PROJECT_DIR/sources.txt"
echo "Done. Run with: java -jar BusTicketSystem.jar"
