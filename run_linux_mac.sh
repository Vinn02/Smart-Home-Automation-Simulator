#!/usr/bin/env bash
set -e
mkdir -p bin
echo "Mengompilasi Smart Home Automation Simulator (D02)..."
javac -encoding UTF-8 -d bin \
  src/main/java/smarthome/model/*.java \
  src/main/java/smarthome/service/*.java \
  src/main/java/smarthome/ui/*.java \
  src/main/java/smarthome/*.java
echo "Kompilasi berhasil! Menjalankan aplikasi..."
java -cp bin smarthome.Main
