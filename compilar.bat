@echo off
REM Compila el proyecto y genera dist\MemoriaEstructuras.jar (Windows)
cd /d "%~dp0"
if exist out\main rmdir /s /q out\main
if exist dist rmdir /s /q dist
mkdir out\main
mkdir dist
dir /s /b src\main\java\*.java > out\fuentes.txt
javac --release 11 -encoding UTF-8 -d out\main @out\fuentes.txt || exit /b 1
echo Main-Class: memoria.Main> out\manifest.txt
jar cfm dist\MemoriaEstructuras.jar out\manifest.txt -C out\main .
echo Listo: dist\MemoriaEstructuras.jar
