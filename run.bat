@echo off
if not exist out mkdir out

REM Compile
javac -d out -sourcepath src src\wildrescue\Main.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

REM Run
java -cp out wildrescue.Main
pause
