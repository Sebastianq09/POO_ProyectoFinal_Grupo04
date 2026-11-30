@echo off
chcp 65001 > nul
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
if errorlevel 1 (
    echo Error de compilacion. Verifique que tiene instalado el JDK.
    del fuentes.txt
    pause
    exit /b 1
)
del fuentes.txt
java -cp out textil.Main
