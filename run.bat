@echo off
REM Zdroj (AI:W): vygenerované pomocou AI (Google Antigravity / Gemini, podrobnosti v AI_USAGE.md)
setlocal
cd /d "%~dp0"

set "JAR_FILE=TheBee-Trading-Journal-1.0.0.jar"

where java >nul 2>nul
if errorlevel 1 (
    echo Chyba: Java 21+ nebola najdena v PATH. Nainstalujte prosim JDK/JRE 21+.
    pause
    exit /b 1
)

if exist "%JAR_FILE%" (
    java -jar "%JAR_FILE%"
    if errorlevel 1 pause
    exit /b %errorlevel%
)

if exist "src" (
    if not exist "out" mkdir out
    javac -encoding UTF-8 -d out src\Main.java src\Model\*.java src\Storage\*.java src\Parser\*.java src\Repository\*.java src\Service\*.java src\Controller\*.java src\View\*.java
    if errorlevel 1 (
        echo Chyba pri kompilacii projektu.
        pause
        exit /b 1
    )
    java -cp out Main
    if errorlevel 1 pause
    exit /b %errorlevel%
)

echo Chyba: Nenasiel sa subor %JAR_FILE% ani priecinok src\.
pause
exit /b 1
