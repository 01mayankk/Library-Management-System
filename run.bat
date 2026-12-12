@echo off
REM Compiles and runs the project (Windows). Usage: run.bat [--demo]
cd /d "%~dp0"
set JAR=lib\sqlite-jdbc-3.46.1.3.jar
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out -cp "%JAR%" @sources.txt
if errorlevel 1 exit /b 1
del sources.txt
java -cp "out;%JAR%" com.library.Main %*
