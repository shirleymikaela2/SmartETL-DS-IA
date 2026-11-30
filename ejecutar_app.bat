@echo off
chcp 65001 >nul
if not exist out mkdir out

echo [SmartETL-DS-IA] Buscando fuentes Java...
dir /s /b src\*.java > out\fuentes.txt

echo [SmartETL-DS-IA] Compilando proyecto...
javac -encoding UTF-8 -d out @out\fuentes.txt
if errorlevel 1 (
    echo [ERROR] Fallo la compilacion. Revisa los mensajes anteriores.
    pause
    exit /b 1
)

echo [SmartETL-DS-IA] Abriendo aplicacion de escritorio (Java Swing)...
start "" javaw -Xmx1g -cp out ui.SmartETLApp
