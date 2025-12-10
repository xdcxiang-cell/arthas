#!/bin/bash

# Arthas Lite startup script
JAR_FILE="target/arthas-lite-3.7.0-shaded.jar"

if [ ! -f "$JAR_FILE" ]; then
    echo "Error: $JAR_FILE not found. Please run 'mvn clean package' first."
    exit 1
fi

java -jar "$JAR_FILE" "$@"