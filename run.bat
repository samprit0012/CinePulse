@echo off
setlocal
cd /d "%~dp0"

if not exist "%~dp0mvnw.cmd" (
    echo The Maven Wrapper was not found: "%~dp0mvnw.cmd"
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo Java was not found on PATH. Install JDK 21 and try again.
    exit /b 1
)

java -version 2>&1 | findstr /C:"21." >nul
if errorlevel 1 (
    echo CinePulse requires Java 21. Check that java on PATH is JDK 21.
    exit /b 1
)

if not defined CINEPULSE_DB_USERNAME set "CINEPULSE_DB_USERNAME=root"

echo Checking MySQL connection...
powershell -NoProfile -Command "$url = $env:CINEPULSE_DB_URL; if (-not $url) { $url = 'jdbc:mysql://localhost:3306/cinepulse' }; $database = [uri]($url -replace '^jdbc:', ''); if (-not (Test-NetConnection -ComputerName $database.Host -Port $database.Port -InformationLevel Quiet)) { exit 1 }" >nul 2>nul
if errorlevel 1 (
    echo Could not reach MySQL at the address configured in CINEPULSE_DB_URL.
    echo Start the MySQL Windows service, then confirm port 3306 with Test-NetConnection.
    echo See README.md for MySQL installation and startup steps.
    exit /b 1
)

echo Starting CinePulse. Once the server is ready, open http://localhost:8080
echo Ensure MySQL is running and your database credentials are configured.
call "%~dp0mvnw.cmd" spring-boot:run
exit /b %errorlevel%
