@echo off
cd /d "%~dp0"
if not exist dist\MemoriaEstructuras.jar call compilar.bat
java -Dfile.encoding=UTF-8 -jar dist\MemoriaEstructuras.jar
