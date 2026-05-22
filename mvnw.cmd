@REM ----------------------------------------------------------------------------
@REM Maven Wrapper (Windows) - 轻量版
@REM 首次运行时自动下载 Maven 3.9.6 到 .mvn\apache-maven-3.9.6
@REM 设置 JAVA_HOME 指向项目预期的 JDK 21 路径
@REM ----------------------------------------------------------------------------
@echo off
setlocal enabledelayedexpansion

set "BASE_DIR=%~dp0"
if "%BASE_DIR:~-1%"=="\" set "BASE_DIR=%BASE_DIR:~0,-1%"

set "MVN_VERSION=3.9.6"
set "MVN_HOME=%BASE_DIR%\.mvn\apache-maven-%MVN_VERSION%"
set "MVN_DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VERSION%/apache-maven-%MVN_VERSION%-bin.zip"

@REM JAVA_HOME 自动检测
if not defined JAVA_HOME (
    if exist "C:\Users\%USERNAME%\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.11.10-hotspot" (
        set "JAVA_HOME=C:\Users\%USERNAME%\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.11.10-hotspot"
        echo [mvnw] JAVA_HOME 自动指向: !JAVA_HOME!
    )
)

if not exist "%MVN_HOME%\bin\mvn.cmd" (
    echo [mvnw] 首次运行,下载 Maven %MVN_VERSION%...
    if not exist "%BASE_DIR%\.mvn" mkdir "%BASE_DIR%\.mvn"
    set "ZIP_FILE=%BASE_DIR%\.mvn\maven.zip"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri '%MVN_DOWNLOAD_URL%' -OutFile '!ZIP_FILE!'"
    if errorlevel 1 (
        echo [mvnw] 下载失败,请检查网络
        exit /b 1
    )
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Path '!ZIP_FILE!' -DestinationPath '%BASE_DIR%\.mvn' -Force"
    del "!ZIP_FILE!"
    echo [mvnw] Maven %MVN_VERSION% 安装完成: %MVN_HOME%
)

"%MVN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
