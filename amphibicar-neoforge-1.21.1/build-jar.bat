@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo ========================================================
echo   AmphibiCar 4WD - 1-Click NeoForge 1.21.1 JAR Builder
echo ========================================================
echo.

REM --- 1. Check for Java 21 ---
set "NEED_JAVA=1"
where java >nul 2>nul
if %errorlevel%==0 (
    for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do (
        set "JVER=%%~v"
        for /f "tokens=1 delims=." %%m in ("!JVER!") do (
            if %%m GEQ 21 set "NEED_JAVA=0"
        )
    )
)

if "!NEED_JAVA!"=="1" (
    echo [!] Java 21 JDK is required to build Minecraft 1.21.1 mods.
    where winget >nul 2>nul
    if %errorlevel%==0 (
        echo [*] Installing Eclipse Temurin JDK 21 via winget...
        winget install -e --id EclipseAdoptium.Temurin.21.JDK --accept-source-agreements --accept-package-agreements
        echo.
        echo [!] Java 21 installed! Please CLOSE this window and double-click build-jar.bat again.
        pause
        exit /b 0
    ) else (
        echo Please download and install Java 21 JDK from:
        echo https://adoptium.net/temurin/releases/?version=21
        echo Then double-click build-jar.bat again.
        pause
        exit /b 1
    )
)

REM --- 2. Locate or download portable Gradle 8.10.2 ---
set "GRADLE_CMD=gradle"
where gradle >nul 2>nul
if not %errorlevel%==0 (
    set "GRADLE_DIR=%~dp0.gradle-local\gradle-8.10.2"
    set "GRADLE_CMD=!GRADLE_DIR!\bin\gradle.bat"
    if not exist "!GRADLE_CMD!" (
        echo [*] Downloading portable Gradle 8.10.2 (one-time setup)...
        if not exist "%~dp0.gradle-local" mkdir "%~dp0.gradle-local"
        powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.10.2-bin.zip' -OutFile '%~dp0.gradle-local\gradle.zip'"
        if not exist "%~dp0.gradle-local\gradle.zip" (
            echo [X] Failed to download Gradle. Please check your internet connection.
            pause
            exit /b 1
        )
        echo [*] Extracting Gradle...
        powershell -NoProfile -Command "Expand-Archive -Path '%~dp0.gradle-local\gradle.zip' -DestinationPath '%~dp0.gradle-local' -Force"
        del "%~dp0.gradle-local\gradle.zip"
    )
)

REM --- 3. Build the mod JAR ---
echo.
echo [*] Downloading NeoForge 1.21.1 dependencies and compiling .jar...
echo     (First build takes 1-3 minutes)
echo.
call "%GRADLE_CMD%" build --no-daemon
if not %errorlevel%==0 (
    echo.
    echo [X] Build failed. Check the error log above.
    pause
    exit /b 1
)

REM --- 4. Copy finished JAR right next to this script ---
for %%f in ("build\libs\amphibicar-neoforge-1.21.1-*.jar") do (
    copy /Y "%%f" "%~dp0%%~nxf" >nul
    echo.
    echo ========================================================
    echo   SUCCESS! Drag-and-drop mod JAR ready:
    echo   %~dp0%%~nxf
    echo ========================================================
    echo   Drop that .jar straight into your Minecraft 1.21.1
    echo   NeoForge "mods" folder!
)
echo.
pause
