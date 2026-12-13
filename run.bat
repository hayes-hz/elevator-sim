@echo off
setlocal
cd /d "%~dp0"

rem jar 名称与顶层目录名一致（此处不含中文字面量，避免编码问题）
for %%I in ("%CD%") do set "APPNAME=%%~nxI"

if not defined APPNAME (
    echo [ERROR] Cannot determine the application name from the folder path.
    pause
    exit /b 1
)

if not exist "%APPNAME%.jar" (
    echo [ERROR] %APPNAME%.jar not found. Please run build.bat first.
    pause
    exit /b 1
)

start "" javaw -Dfile.encoding=UTF-8 -jar "%~dp0%APPNAME%.jar"
exit /b 0
