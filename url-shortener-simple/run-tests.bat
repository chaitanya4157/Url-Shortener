@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out -sourcepath src\main\java;src\test\java src\test\java\com\urlshortener\TestRunner.java
if errorlevel 1 (
  echo Compile failed.
  pause
  exit /b 1
)
java -cp out com.urlshortener.TestRunner
pause
