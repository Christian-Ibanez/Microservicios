@echo off
REM Script para instalar OpenJDK 17 en Windows

echo ========================================
echo Instalador OpenJDK 17
echo ========================================

REM Crear directorio de instalacion
set INSTALL_DIR=C:\OpenJDK17
if not exist %INSTALL_DIR% mkdir %INSTALL_DIR%

echo.
echo Descargando OpenJDK 17...
REM Descargar desde un CDN
powershell -Command "(New-Object System.Net.ServicePointManager).SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; (New-Object System.Net.WebClient).DownloadFile('https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.9+9/OpenJDK17U-jdk_x64_windows_hotspot_17.0.9_9.zip', 'C:\openjdk17.zip')"

if exist C:\openjdk17.zip (
    echo.
    echo Extrayendo archivos...
    powershell -Command "Expand-Archive -Path 'C:\openjdk17.zip' -DestinationPath 'C:\' -Force"
    
    REM Mover la carpeta descomprimida a OpenJDK17
    for /d %%D in (C:\jdk-17*) do (
        if exist "%INSTALL_DIR%" rmdir /s /q "%INSTALL_DIR%"
        move "%%D" "%INSTALL_DIR%"
    )
    
    REM Configurar JAVA_HOME
    setx JAVA_HOME "%INSTALL_DIR%"
    setx PATH "%INSTALL_DIR%\bin;%PATH%"
    
    REM Limpiar el zip
    del /f /q C:\openjdk17.zip
    
    echo.
    echo ========================================
    echo Instalacion completada!
    echo JAVA_HOME configurada como: %INSTALL_DIR%
    echo ========================================
    echo.
    echo Por favor, cierra y reabre la terminal/PowerShell
    echo para que los cambios tomen efecto.
    echo.
    echo Despues ejecuta:
    echo   .\mvnw.cmd clean install
    echo ========================================
) else (
    echo Error: No se pudo descargar OpenJDK 17
    echo Descargalo manualmente desde:
    echo https://github.com/adoptium/temurin17-binaries/releases
    echo.
    echo Luego configura JAVA_HOME en variables de entorno de Windows
)

pause
