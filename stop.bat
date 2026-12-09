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
call :detect_tomcat
if not defined CATALINA_HOME goto :done
call :detect_tomcat_port
powershell -NoProfile -Command "$c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', %TOMCAT_PORT%); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if errorlevel 1 goto :done

:stop_local
call :detect_tomcat
if not defined CATALINA_HOME goto :no_tomcat
call :detect_tomcat_port

powershell -NoProfile -Command "$c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', %TOMCAT_PORT%); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if errorlevel 1 goto :tomcat_already_stopped

echo [INFO] Stopping local Apache Tomcat 10.1 on port %TOMCAT_PORT% ^(%CATALINA_HOME%^)...
call "%CATALINA_HOME%\bin\shutdown.bat"
powershell -NoProfile -Command "Start-Sleep -Seconds 2" >nul 2>&1
echo [OK] Local Tomcat shutdown requested.
goto :check_clean_flag

:no_tomcat
echo [WARN] Neither running Docker daemon nor Apache Tomcat 10.1 installation found.
goto :done

:tomcat_already_stopped
echo [INFO] Local Tomcat on port %TOMCAT_PORT% is already stopped.

:check_clean_flag
if /I not "%~1"=="--clean" goto :done
if exist "%CATALINA_HOME%\webapps\learnsphere.war" del /f /q "%CATALINA_HOME%\webapps\learnsphere.war"
if exist "%CATALINA_HOME%\webapps\learnsphere" rmdir /s /q "%CATALINA_HOME%\webapps\learnsphere"
echo [OK] Removed deployed learnsphere WAR from local Tomcat webapps.
goto :done

:detect_tomcat
set "CATALINA_HOME="
for /f "usebackq delims=" %%T in (`powershell -NoProfile -Command "$pats = @($env:CATALINA_HOME, (Join-Path $env:USERPROFILE 'apache-tomcat-10*'), 'C:\apache-tomcat-10*', 'C:\tomcat-10*', 'C:\Program Files\Apache Software Foundation\Tomcat 10*'); foreach ($p in $pats) { if (-not $p) { continue }; foreach ($dir in (Get-Item $p -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) { if (Test-Path (Join-Path $dir.FullName 'bin\catalina.bat')) { $dir.FullName; exit 0 } } }; exit 1"`) do set "CATALINA_HOME=%%T"
exit /b 0

:detect_tomcat_port
set "TOMCAT_PORT=8080"
for /f "usebackq delims=" %%P in (`powershell -NoProfile -Command "try { [xml]$x = Get-Content -Raw (Join-Path $env:CATALINA_HOME 'conf\server.xml'); $c = $x.Server.Service.Connector | Where-Object { $_.protocol -like 'HTTP/*' -and $_.SSLEnabled -ne 'true' } | Select-Object -First 1; if ($c -and $c.port) { $c.port } else { '8080' } } catch { '8080' }"`) do set "TOMCAT_PORT=%%P"
exit /b 0

:done
echo.
endlocal
exit /b 0
