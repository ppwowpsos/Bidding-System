@echo off
setlocal
title ClearBid Launcher

echo ========================================
echo   ClearBid One-Click Startup
echo ========================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java is not installed or not in PATH.
  echo Install Java 17+, then run this file again.
  pause
  exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Maven is not installed or not in PATH.
  echo Install Maven, then run this file again.
  pause
  exit /b 1
)

cd /d "%~dp0backend"
if errorlevel 1 (
  echo [ERROR] Cannot find backend folder.
  pause
  exit /b 1
)

set TMPDIR=%~dp0temp
if not exist "%TMPDIR%" mkdir "%TMPDIR%"
set MAVEN_REPO=%TMPDIR%\m2repo
if not exist "%MAVEN_REPO%" mkdir "%MAVEN_REPO%"
set TEMP=%TMPDIR%
set TMP=%TMPDIR%
set MAVEN_OPTS=-Djava.io.tmpdir="%TMPDIR%"
set JAVA_TOOL_OPTIONS=-Djava.io.tmpdir="%TMPDIR%"
set CLEARBID_H2_CONSOLE_ENABLED=true
set CLEARBID_SEED_DEMO_DATA=true

echo Checking Java and Maven versions...
java -version
call mvn -version
echo.

echo Starting backend server...
echo App URL: http://localhost:8084
echo H2 URL : http://localhost:8084/h2-console
echo.
echo Press Ctrl+C to stop.
echo.

call mvn -Dmaven.repo.local="%MAVEN_REPO%" clean package -DskipTests -X
if errorlevel 1 (
  echo [ERROR] Build failed. Check the output above for details.
  pause
  exit /b 1
)

call mvn -Dmaven.repo.local="%MAVEN_REPO%" spring-boot:run
set EXIT_CODE=%ERRORLEVEL%

echo.
if %EXIT_CODE% neq 0 (
  echo [ERROR] Server exited with code %EXIT_CODE%.
) else (
  echo Server stopped.
)
pause
exit /b %EXIT_CODE%
