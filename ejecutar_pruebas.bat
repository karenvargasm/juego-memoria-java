@echo off
REM Compila y ejecuta las pruebas automaticas - Windows
cd /d "%~dp0"
if exist out\test rmdir /s /q out\test
mkdir out\test
dir /s /b src\main\java\*.java src\test\java\*.java > out\fuentes_test.txt
javac --release 11 -encoding UTF-8 -d out\test @out\fuentes_test.txt || exit /b 1
java -Dfile.encoding=UTF-8 -cp out\test memoria.EjecutarPruebas
