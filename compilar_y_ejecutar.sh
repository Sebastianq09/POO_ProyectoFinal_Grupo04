#!/bin/sh
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java') || exit 1
java -cp out textil.Main
