@echo off
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
  echo Compile failed. See the errors above.
  pause
  exit /b 1
)
java -cp out Main
