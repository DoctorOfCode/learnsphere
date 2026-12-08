@echo off
setlocal EnableExtensions

cd /d "%~dp0"
title LearnSphere - Stopping Services

echo ============================================================
echo   LearnSphere LMS - Stopping Services
echo ============================================================
echo.

where docker >nul 2>&1
if errorlevel 1 goto :stop_local

docker info >nul 2>&1
if errorlevel 1 goto :stop_local

if /I "%~1"=="--clean" goto :docker_clean
if /I "%~1"=="-v" goto :docker_clean

echo [INFO] Stopping Docker containers ^(preserving learnsphere_mysql_data volume^)...
docker compose down --remove-orphans
if errorlevel 1 (
    echo [ERROR] Failed to stop LearnSphere containers cleanly.
    pause
    exit /b 1
)
echo [OK] Docker containers stopped. Pass "--clean" or "-v" to also delete the MySQL volume.
goto :stop_local_check

:docker_clean
echo [INFO] Stopping Docker containers and removing learnsphere_mysql_data volume...
docker compose down -v --remove-orphans
if errorlevel 1 (
    echo [ERROR] Failed to clean LearnSphere containers and volumes.
    pause
    exit /b 1
)
echo [OK] Docker containers and MySQL data volume removed.

:stop_local_check
powershell -NoProfile -Command "$c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', 8080); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if errorlevel 1 goto :done

:stop_local
for /f "usebackq delims=" %%T in (`powershell -NoProfile -Command "$pats = @($env:CATALINA_HOME, (Join-Path $env:USERPROFILE 'apache-tomcat-10*'), 'C:\apache-tomcat-10*', 'C:\tomcat-10*', 'C:\Program Files\Apache Software Foundation\Tomcat 10*'); foreach ($p in $pats) { if (-not $p) { continue }; foreach ($dir in (Get-Item $p -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) { if (Test-Path (Join-Path $dir.FullName 'bin\shutdown.bat')) { $dir.FullName; exit 0 } } }; exit 1"`) do set "CATALINA_HOME=%%T"

if not defined CATALINA_HOME (
    echo [WARN] Neither running Docker daemon nor Apache Tomcat 10.1 installation found.
    goto :done
)

powershell -NoProfile -Command "$c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', 8080); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if errorlevel 1 (
    echo [INFO] Local Tomcat on port 8080 is already stopped.
) else (
    echo [INFO] Stopping local Apache Tomcat 10.1 ^(%CATALINA_HOME%^)...
    call "%CATALINA_HOME%\bin\shutdown.bat"
    powershell -NoProfile -Command "Start-Sleep -Seconds 2" >nul 2>&1
    echo [OK] Local Tomcat shutdown requested.
)

if /I "%~1"=="--clean" (
    if exist "%CATALINA_HOME%\webapps\learnsphere.war" del /f /q "%CATALINA_HOME%\webapps\learnsphere.war"
    if exist "%CATALINA_HOME%\webapps\learnsphere" rmdir /s /q "%CATALINA_HOME%\webapps\learnsphere"
    echo [OK] Removed deployed learnsphere WAR from local Tomcat webapps.
)

:done
echo.
endlocal
exit /b 0
