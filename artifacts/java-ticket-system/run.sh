#!/bin/bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"

cd "$PROJECT_DIR"

if [ ! -f "BusTicketSystem.jar" ]; then
    echo "JAR not found. Compiling first..."
    bash compile.sh
fi

mkdir -p data
java -jar BusTicketSystem.jar
