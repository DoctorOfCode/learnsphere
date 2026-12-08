@echo off
setlocal EnableExtensions

cd /d "%~dp0"
title LearnSphere - Starting Services

echo ============================================================
echo   LearnSphere LMS - Windows Launcher
echo ============================================================
echo.

if /I "%~1"=="--local" goto :local_mode

where docker >nul 2>&1
if errorlevel 1 goto :docker_unavailable

docker info >nul 2>&1
if errorlevel 1 goto :docker_stopped

echo [INFO] Docker daemon detected. Launching via Docker Compose...
call :ensure_env_docker
if errorlevel 1 goto :fail

echo [INFO] Building and starting LearnSphere containers ^(MySQL 8 + Tomcat 10.1^)...
docker compose up --build -d
if errorlevel 1 (
    echo [ERROR] docker compose failed. Run "docker compose logs" for details.
    goto :fail
)

set "TARGET_URL=http://localhost:8080/"
call :wait_http "%TARGET_URL%"
echo.
if "%READY%"=="1" (
    echo [OK] LearnSphere is live at http://localhost:8080
    echo      Demo login ^(when APP_ENV=development^):
    echo        Admin:      admin@learnsphere.dev / LearnSphere@2026
    echo        Instructor: marcus@learnsphere.dev / LearnSphere@2026
    echo        Student:    alex@learnsphere.dev   / LearnSphere@2026
    echo      Use stop.bat to shut down services cleanly.
    start "" "http://localhost:8080"
) else (
    echo [WARN] Containers started, but Tomcat is still warming up on http://localhost:8080.
    echo        Check container logs with: docker compose logs -f
)
echo.
endlocal
exit /b 0

:docker_unavailable
echo [INFO] Docker CLI not found on PATH. Falling back to local Tomcat 10.1 + MySQL 8 mode...
goto :local_mode

:docker_stopped
echo [INFO] Docker is installed but daemon is not running. Falling back to local Tomcat 10.1 + MySQL 8 mode...
goto :local_mode

:local_mode
echo.
call :detect_jdk
if errorlevel 1 goto :fail

call :detect_maven
if errorlevel 1 goto :fail

call :detect_tomcat
if errorlevel 1 goto :fail

echo [OK] JDK:    %JAVA_HOME%
echo [OK] Maven:  %MVN_CMD%
echo [OK] Tomcat: %CATALINA_HOME%
echo.

call :ensure_env_local
if errorlevel 1 goto :fail

call :load_env_file
if "%APP_BASE_URL%"=="" set "APP_BASE_URL=http://localhost:8080/learnsphere"
if "%APP_BASE_URL%"=="http://localhost:8080" set "APP_BASE_URL=http://localhost:8080/learnsphere"
if "%APP_ENV%"=="" set "APP_ENV=development"

call :check_mysql
if errorlevel 1 goto :fail

echo [INFO] Packaging learnsphere.war via Maven...
call "%MVN_CMD%" -B package -DskipTests
if errorlevel 1 (
    echo [ERROR] Maven WAR build failed.
    goto :fail
)

if not exist "target\learnsphere.war" (
    echo [ERROR] Expected target\learnsphere.war was not produced.
    goto :fail
)

call :check_port_8080
if "%PORT_8080_OPEN%"=="1" (
    echo [INFO] Tomcat already listening on port 8080. Stopping gracefully before redeploy...
    call "%CATALINA_HOME%\bin\shutdown.bat" >nul 2>&1
    powershell -NoProfile -Command "Start-Sleep -Seconds 3" >nul 2>&1
)

if exist "%CATALINA_HOME%\webapps\learnsphere" rmdir /s /q "%CATALINA_HOME%\webapps\learnsphere"
copy /y "target\learnsphere.war" "%CATALINA_HOME%\webapps\learnsphere.war" >nul
if errorlevel 1 (
    echo [ERROR] Failed to deploy learnsphere.war to %CATALINA_HOME%\webapps\.
    goto :fail
)

echo [INFO] Starting Apache Tomcat 10.1 with .env settings...
call "%CATALINA_HOME%\bin\startup.bat"
if errorlevel 1 (
    echo [ERROR] Failed to launch Tomcat startup.bat.
    goto :fail
)

set "TARGET_URL=http://localhost:8080/learnsphere/"
call :wait_http "%TARGET_URL%"
echo.
if "%READY%"=="1" (
    echo [OK] LearnSphere is live at http://localhost:8080/learnsphere
    echo      Demo login ^(when APP_ENV=development^):
    echo        Admin:      admin@learnsphere.dev / LearnSphere@2026
    echo        Instructor: marcus@learnsphere.dev / LearnSphere@2026
    echo        Student:    alex@learnsphere.dev   / LearnSphere@2026
    echo      Use stop.bat to stop Tomcat cleanly.
    start "" "http://localhost:8080/learnsphere"
) else (
    echo [WARN] Tomcat started, but /learnsphere is still initializing.
    echo        Inspect %CATALINA_HOME%\logs\catalina*.log or %CATALINA_HOME%\logs\learnsphere.log.
)
echo.
endlocal
exit /b 0

:ensure_env_docker
if exist ".env" exit /b 0
if not exist ".env.example" (
    echo [ERROR] Neither .env nor .env.example was found in %CD%.
    exit /b 1
)
echo [INFO] Creating local .env from .env.example with generated passwords...
powershell -NoProfile -Command "$c = Get-Content -Raw '.env.example'; $c = $c.Replace('replace_with_strong_db_password', [guid]::NewGuid().ToString('N')); $c = $c.Replace('replace_with_strong_root_password', [guid]::NewGuid().ToString('N')); [System.IO.File]::WriteAllText((Join-Path (Get-Location) '.env'), $c)"
if errorlevel 1 (
    echo [ERROR] Failed to initialize .env file.
    exit /b 1
)
exit /b 0

:ensure_env_local
if not exist ".env" (
    if not exist ".env.example" (
        echo [ERROR] Neither .env nor .env.example was found in %CD%.
        exit /b 1
    )
    copy /y ".env.example" ".env" >nul
)
powershell -NoProfile -Command "$raw = Get-Content -Raw '.env'; if ($raw -match '(?m)^DB_PASSWORD=\s*(?:replace_with_strong_db_password)?\s*$') { exit 10 } else { exit 0 }"
if errorlevel 10 (
    echo [SETUP] Local MySQL credentials are needed once to save in gitignored .env:
    set /p "INPUT_DB_USER=        MySQL username [default: root]: "
    if "%INPUT_DB_USER%"=="" set "INPUT_DB_USER=root"
    for /f "usebackq delims=" %%P in (`powershell -NoProfile -Command "$s = Read-Host '        MySQL password (hidden)' -AsSecureString; $b = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($s); try { [Runtime.InteropServices.Marshal]::PtrToStringAuto($b) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b) }"`) do set "INPUT_DB_PASS=%%P"
    powershell -NoProfile -Command "$lines = Get-Content '.env'; $u = $env:INPUT_DB_USER; $p = $env:INPUT_DB_PASS; $out = foreach ($l in $lines) { if ($l -match '^DB_USER=') { 'DB_USER=' + $u } elseif ($l -match '^DB_PASSWORD=') { 'DB_PASSWORD=' + $p } elseif ($l -match '^APP_BASE_URL=') { 'APP_BASE_URL=http://localhost:8080/learnsphere' } else { $l } }; [System.IO.File]::WriteAllLines((Join-Path (Get-Location) '.env'), $out, [System.Text.UTF8Encoding]::new($false))"
    set "INPUT_DB_PASS="
    set "INPUT_DB_USER="
)
exit /b 0

:load_env_file
for /f "usebackq eol=# tokens=1,* delims==" %%A in (".env") do (
    if not "%%~A"=="" set "%%~A=%%~B"
)
exit /b 0

:detect_jdk
for /f "usebackq delims=" %%D in (`powershell -NoProfile -Command "$roots = @('C:\Program Files\Microsoft\jdk-21*', 'C:\Program Files\Microsoft\jdk-17*', 'C:\Program Files\Eclipse Adoptium\jdk-21*', 'C:\Program Files\Eclipse Adoptium\jdk-17*', 'C:\Program Files\Java\jdk-21*', 'C:\Program Files\Java\jdk-17*', $env:JAVA_HOME); foreach ($r in $roots) { if (-not $r) { continue }; foreach ($dir in (Get-Item $r -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) { if (Test-Path (Join-Path $dir.FullName 'bin\java.exe')) { $dir.FullName; exit 0 } } }; exit 1"`) do set "JAVA_HOME=%%D"
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERROR] JDK 17 or JDK 21 was not found. Install Temurin/Microsoft JDK 17 or 21 and set JAVA_HOME.
    exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
exit /b 0

:detect_maven
set "MVN_CMD="
for /f "usebackq delims=" %%M in (`where mvn.cmd 2^>nul`) do if not defined MVN_CMD set "MVN_CMD=%%M"
if defined MVN_CMD exit /b 0
for /f "usebackq delims=" %%M in (`powershell -NoProfile -Command "$pats = @((Join-Path $env:USERPROFILE 'apache-maven-*\bin\mvn.cmd'), 'C:\apache-maven-*\bin\mvn.cmd', 'C:\Program Files\Apache*\bin\mvn.cmd'); foreach ($p in $pats) { $hit = Get-Item $p -ErrorAction SilentlyContinue | Sort-Object FullName -Descending | Select-Object -First 1; if ($hit) { $hit.FullName; exit 0 } }; exit 1"`) do set "MVN_CMD=%%M"
if not defined MVN_CMD (
    echo [ERROR] Maven ^(mvn.cmd^) was not found. Install Maven 3.9+ or add it to PATH.
    exit /b 1
)
exit /b 0

:detect_tomcat
for /f "usebackq delims=" %%T in (`powershell -NoProfile -Command "$pats = @($env:CATALINA_HOME, (Join-Path $env:USERPROFILE 'apache-tomcat-10*'), 'C:\apache-tomcat-10*', 'C:\tomcat-10*', 'C:\Program Files\Apache Software Foundation\Tomcat 10*'); foreach ($p in $pats) { if (-not $p) { continue }; foreach ($dir in (Get-Item $p -ErrorAction SilentlyContinue | Sort-Object Name -Descending)) { if (Test-Path (Join-Path $dir.FullName 'bin\catalina.bat')) { $dir.FullName; exit 0 } } }; exit 1"`) do set "CATALINA_HOME=%%T"
if not exist "%CATALINA_HOME%\bin\catalina.bat" (
    echo [ERROR] Apache Tomcat 10.1 was not found. Install Tomcat 10.1 or set CATALINA_HOME.
    exit /b 1
)
exit /b 0

:check_mysql
powershell -NoProfile -Command "$c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', 3306); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if not errorlevel 1 goto :mysql_running

echo [INFO] Port 3306 is closed. Attempting to start MySQL80 service...
net start MySQL80 >nul 2>&1
if not errorlevel 1 goto :mysql_wait

echo [INFO] Requesting administrator permission via Windows UAC to start MySQL80...
powershell -NoProfile -Command "try { Start-Process -FilePath 'net' -ArgumentList 'start','MySQL80' -Verb RunAs -WindowStyle Hidden -Wait; exit 0 } catch { exit 1 }" >nul 2>&1
if errorlevel 1 goto :mysql_uac_fail

:mysql_wait
powershell -NoProfile -Command "$deadline = (Get-Date).AddSeconds(15); while ((Get-Date) -lt $deadline) { $c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', 3306); $c.Close(); exit 0 } catch {}; Start-Sleep -Seconds 1 }; exit 1" >nul 2>&1
if not errorlevel 1 goto :mysql_running

:mysql_uac_fail
echo [ERROR] MySQL is not running on port 3306.
echo         Please approve the UAC prompt or start MySQL80 from Services ^(services.msc^), then re-run start.bat.
exit /b 1

:mysql_running
set "MYSQL_EXE="
for /f "usebackq delims=" %%Q in (`where mysql.exe 2^>nul`) do if not defined MYSQL_EXE set "MYSQL_EXE=%%Q"
if not defined MYSQL_EXE (
    for /f "usebackq delims=" %%Q in (`powershell -NoProfile -Command "$hit = Get-Item 'C:\Program Files\MySQL\MySQL Server*\bin\mysql.exe' -ErrorAction SilentlyContinue | Sort-Object FullName -Descending | Select-Object -First 1; if ($hit) { $hit.FullName }"`) do set "MYSQL_EXE=%%Q"
)
if not defined MYSQL_EXE (
    echo [WARN] mysql.exe not found; skipping automatic schema/seed check.
    exit /b 0
)

set "MYSQL_PWD=%DB_PASSWORD%"
set "TBL_COUNT="
for /f "usebackq delims=" %%C in (`powershell -NoProfile -Command "& $env:MYSQL_EXE --protocol=tcp --default-character-set=utf8mb4 -u $env:DB_USER -N -s -e 'SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=''learnsphere'' AND table_name=''users'';' 2>$null"`) do set "TBL_COUNT=%%C"
if "%TBL_COUNT%"=="" (
    echo [WARN] Could not query MySQL as '%DB_USER%'. Check DB_USER / DB_PASSWORD in .env if login fails.
    set "MYSQL_PWD="
    exit /b 0
)
if "%TBL_COUNT%"=="0" (
    echo [INFO] Initializing learnsphere database schema...
    "%MYSQL_EXE%" --protocol=tcp --default-character-set=utf8mb4 -u "%DB_USER%" < "database\schema.sql"
    if errorlevel 1 (
        echo [ERROR] Failed importing database\schema.sql.
        set "MYSQL_PWD="
        exit /b 1
    )
    if /I "%APP_ENV%"=="development" (
        echo [INFO] Loading development sample data ^(database\seed.sql^)...
        "%MYSQL_EXE%" --protocol=tcp --default-character-set=utf8mb4 -u "%DB_USER%" learnsphere < "database\seed.sql"
    )
)
set "MYSQL_PWD="
exit /b 0

:check_port_8080
set "PORT_8080_OPEN=0"
powershell -NoProfile -Command "$c = New-Object System.Net.Sockets.TcpClient; try { $c.Connect('127.0.0.1', 8080); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if not errorlevel 1 set "PORT_8080_OPEN=1"
exit /b 0

:wait_http
echo.
echo [INFO] Waiting for %~1 to respond...
set "READY=0"
powershell -NoProfile -Command "$url = '%~1'; $deadline = (Get-Date).AddSeconds(90); while ((Get-Date) -lt $deadline) { try { $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 2; if ($r.StatusCode -ge 200 -and $r.StatusCode -lt 400) { exit 0 } } catch {}; Start-Sleep -Seconds 2 }; exit 1" >nul 2>&1
if not errorlevel 1 set "READY=1"
exit /b 0

:fail
echo.
pause
exit /b 1
