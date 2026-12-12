#!/bin/bash
# Compiles and runs the project (Linux / macOS). Usage: ./run.sh [--demo]
cd "$(dirname "$0")"
JAR=lib/sqlite-jdbc-3.46.1.3.jar
mkdir -p out
javac -d out -cp "$JAR" $(find src -name '*.java') || exit 1
java -cp "out:$JAR" com.library.Main "$@"
