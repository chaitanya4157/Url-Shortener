@echo off
cd /d "%~dp0"
echo Compiling...
if not exist out mkdir out
javac -d out -sourcepath src\main\java src\main\java\com\urlshortener\App.java
if errorlevel 1 (
  echo.
  echo Compile failed. Check that "javac -version" works in this window.
  pause
  exit /b 1
)
echo Starting the app...
java -cp "out;src\main\resources" com.urlshortener.App
pause
