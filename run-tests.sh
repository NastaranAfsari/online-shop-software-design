#!/usr/bin/env bash
# Compiles the application and runs all unit tests (requires JDK 17+).
set -e
cd "$(dirname "$0")"
JUNIT=lib/junit-platform-console-standalone-1.11.4.jar
rm -rf out && mkdir -p out/main out/test
javac --release 17 -encoding UTF-8 -d out/main $(find src/main -name "*.java")
javac --release 17 -encoding UTF-8 -cp "out/main:$JUNIT" -d out/test $(find src/test -name "*.java")
java -jar "$JUNIT" execute --class-path out/main:out/test --scan-class-path out/test
