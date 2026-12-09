@echo off
REM Ejecuta el juego (compila primero si no existe el jar) - Windows
cd /d "%~dp0"
if not exist dist\MemoriaEstructuras.jar call compilar.bat
java -Dfile.encoding=UTF-8 -jar dist\MemoriaEstructuras.jar
