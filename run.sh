#!/bin/sh
mkdir -p out

# Compile
javac -d out -sourcepath src src/wildrescue/Main.java || exit 1

# Run
java -cp out wildrescue.Main
