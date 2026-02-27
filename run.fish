#!/usr/bin/env fish
# Script simple para compilar y ejecutar el demo
mkdir -p out
javac -d out (find src -name '*.java')
if test (count $argv) -eq 0
    java -cp out Main
else
    java -cp out Main $argv
end
