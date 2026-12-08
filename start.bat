@echo off
setlocal EnableExtensions

cd /d "%~dp0"
title LearnSphere — Starting Services

echo ============================================================
echo   LearnSphere LMS — Windows Launcher
echo ============================================================
echo.

where docker >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker CLI was not found on PATH.
    echo Please install Docker Desktop ^(with Compose v2^) or deploy target\learnsphere.war to Tomcat 10.1.
    echo See README.md Section 7 for setup instructions.
    echo.
    pause
    exit /b 1
)

docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker daemon is not running.
    echo Please start Docker Desktop, wait until the engine is ready, and re-run start.bat.
    echo.
    pause
    exit /b 1
)

if not exist ".env" (
    if not exist ".env.example" (
        echo [ERROR] Neither .env nor .env.example was found in %CD%.
        pause
        exit /b 1
    )
    echo [INFO] Creating local .env from .env.example with generated database passwords...
    powershell -NoProfile -Command "$c = Get-Content -Raw '.env.example'; $c = $c.Replace('replace_with_strong_db_password', [guid]::NewGuid().ToString('N')); $c = $c.Replace('replace_with_strong_root_password', [guid]::NewGuid().ToString('N')); [System.IO.File]::WriteAllText((Join-Path (Get-Location) '.env'), $c)"
    if errorlevel 1 (
        echo [ERROR] Failed to initialize .env file.
        pause
        exit /b 1
    )
    echo [OK] Local .env created ^(APP_ENV=development for seeded demo data^).
    echo.
)

echo [INFO] Building and starting LearnSphere containers ^(MySQL 8 + Tomcat 10.1^)...
docker compose up --build -d
if errorlevel 1 (
    echo.
    echo [ERROR] docker compose failed. Run "docker compose logs" for details.
    pause
    exit /b 1
)

echo.
echo [INFO] Waiting for http://localhost:8080 to become ready...
set "READY=0"
powershell -NoProfile -Command "$deadline = (Get-Date).AddSeconds(90); while ((Get-Date) -lt $deadline) { try { $r = Invoke-WebRequest -Uri 'http://localhost:8080/' -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -ge 200 -and $r.StatusCode -lt 400) { exit 0 } } catch {}; Start-Sleep -Seconds 2 }; exit 1" >nul 2>&1
if not errorlevel 1 (
    set "READY=1"
)

echo.
if "%READY%"=="1" (
    echo [OK] LearnSphere is live at http://localhost:8080
    echo      Demo login ^(when seeded with APP_ENV=development^):
    echo        Admin:      admin@learnsphere.dev / LearnSphere@2026
    echo        Instructor: marcus@learnsphere.dev / LearnSphere@2026
    echo        Student:    alex@learnsphere.dev   / LearnSphere@2026
    echo      Use stop.bat to shut down containers cleanly.
    start "" "http://localhost:8080"
) else (
    echo [WARN] Containers started, but Tomcat is still warming up on http://localhost:8080.
    echo        Check container logs with: docker compose logs -f
)

echo.
endlocal
exit /b 0
