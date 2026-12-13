@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

rem ---------------------------------------------------------------
rem  Standard two-level course-design layout:
rem
rem    <CourseName>\                  <- this folder (top level)
rem      <CourseName>.jar             <- packaged executable
rem      <CourseName>_report.docx
rem      ElevatorSim\                 <- IntelliJ IDEA project
rem        ElevatorSim.iml
rem        .idea\
rem        src\
rem        out\production\ElevatorSim\
rem      build.bat / run.bat / manifest.txt
rem      docs\ / tools\
rem
rem  The jar name is derived from this folder's name, so this .bat
rem  contains no non-ASCII literal and cannot be corrupted by the
rem  console code page.
rem ---------------------------------------------------------------

for %%I in ("%CD%") do set "APPNAME=%%~nxI"
if not defined APPNAME set "APPNAME=ElevatorSim"

set "PROJ=ElevatorSim"
set "OUTDIR=%PROJ%\out\production\ElevatorSim"

echo ==========================================================
echo   %APPNAME% - Build Script
echo ==========================================================
echo.

where javac >nul 2>&1
if errorlevel 1 (
    echo [ERROR] javac not found in PATH. Please install JDK 21 or newer.
    pause
    exit /b 1
)

echo [1/3] Compiling sources ...
if exist "%PROJ%\out" rmdir /s /q "%PROJ%\out"
mkdir "%OUTDIR%"
set SRC=
for /r "%PROJ%\src" %%f in (*.java) do set SRC=!SRC! "%%f"
javac --release 21 -encoding UTF-8 -d "%OUTDIR%" !SRC!
if errorlevel 1 goto fail

echo [2/3] Writing manifest ...
> manifest.txt echo Manifest-Version: 1.0
>>manifest.txt echo Main-Class: Main
>>manifest.txt echo Implementation-Title: Elevator Dispatch Simulation System
>>manifest.txt echo Implementation-Version: 1.0
>>manifest.txt echo.

echo [3/3] Packaging %APPNAME%.jar ...
if exist "%APPNAME%.jar" del "%APPNAME%.jar"
jar --create --file "%APPNAME%.jar" --manifest manifest.txt -C "%OUTDIR%" .
if errorlevel 1 goto fail

echo.
echo [OK] Build finished. Jar file: %~dp0%APPNAME%.jar
echo      Double click the jar, or run run.bat to start.
echo.
pause
exit /b 0

:fail
echo.
echo [FAILED] Build aborted. See the messages above.
echo.
pause
exit /b 1
