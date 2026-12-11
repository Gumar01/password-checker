@echo off
cd /d "%~dp0"
where javac >nul 2>nul || (echo Install JDK 17 or newer and add it to PATH. & pause & exit /b 1)
if not exist out mkdir out
javac -encoding UTF-8 --release 17 -d out src\main\java\kz\gumar\password\*.java
if errorlevel 1 (pause & exit /b 1)
xcopy /E /I /Y src\main\resources out >nul
if /I "%1"=="cli" (java -cp out kz.gumar.password.Main --cli) else (java -cp out kz.gumar.password.Main)
pause
