@echo off
setlocal EnableDelayedExpansion
if not exist out mkdir out
> out\desktop-sources.txt (
    for /r src\com\cinepulse %%f in (*.java) do (
        set "source=%%f"
        set "source=!source:\=/!"
        echo "!source!" | findstr /I /C:"/src/com/cinepulse/web/" >nul
        if errorlevel 1 echo "!source!"
    )
)
javac -d out @out\desktop-sources.txt
set "compile_error=%errorlevel%"
del out\desktop-sources.txt
if not "%compile_error%"=="0" exit /b %compile_error%
java -cp out com.cinepulse.Main
