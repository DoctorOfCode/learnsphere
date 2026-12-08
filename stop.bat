@echo off
setlocal EnableExtensions

cd /d "%~dp0"
title LearnSphere — Stopping Services

echo ============================================================
echo   LearnSphere LMS — Stopping Services
echo ============================================================
echo.

where docker >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker CLI was not found on PATH.
    pause
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo [WARN] Docker daemon is not running; containers may already be stopped.
    exit /b 0
)

if /I "%~1"=="--clean" goto :clean_volumes
if /I "%~1"=="-v" goto :clean_volumes

echo [INFO] Stopping containers ^(preserving database volume learnsphere_mysql_data^)...
docker compose down --remove-orphans
if errorlevel 1 (
    echo [ERROR] Failed to stop LearnSphere containers cleanly.
    pause
    exit /b 1
)
echo [OK] Containers stopped. Pass "--clean" or "-v" to also delete the MySQL volume.
goto :done

:clean_volumes
echo [INFO] Stopping containers and removing learnsphere_mysql_data volume...
docker compose down -v --remove-orphans
if errorlevel 1 (
    echo [ERROR] Failed to clean LearnSphere containers and volumes.
    pause
    exit /b 1
)
echo [OK] Containers and MySQL data volume removed.

:done
echo.
endlocal
exit /b 0
