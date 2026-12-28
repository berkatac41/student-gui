@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d build src\Student.java src\StudentGUI.java
if errorlevel 1 goto failed
java -cp build StudentGUI
if not errorlevel 1 exit /b
:failed
echo JDK 17 veya daha yeni bir surum gereklidir.
pause
