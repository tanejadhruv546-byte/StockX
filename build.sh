#!/usr/bin/env bash
# Compiles StockX and packages it as an executable jar (works with JDK 8 or newer).
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
javac -source 1.8 -target 1.8 -nowarn -Xlint:-options -encoding UTF-8 -d out $(find src -name '*.java')
printf 'Main-Class: com.stockx.Main\n' > out/MANIFEST.MF
jar cfm StockX.jar out/MANIFEST.MF -C out com
echo "Built StockX.jar  ->  run with:  java -jar StockX.jar"
