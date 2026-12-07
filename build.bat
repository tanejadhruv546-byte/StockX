@echo off
REM Compiles StockX and packages it as an executable jar (works with JDK 8 or newer).
cd /d %~dp0
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -source 1.8 -target 1.8 -nowarn -Xlint:-options -encoding UTF-8 -d out @sources.txt
del sources.txt
echo Main-Class: com.stockx.Main> out\MANIFEST.MF
jar cfm StockX.jar out\MANIFEST.MF -C out com
echo Built StockX.jar  -  run with:  java -jar StockX.jar
