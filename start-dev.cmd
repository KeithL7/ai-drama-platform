@echo off
REM ============================================================
REM 切片 1 一键启动脚本(后端)
REM 用法:start-dev.cmd
REM   1. 启动 Docker Compose(PG + Redis)
REM   2. 等待 PG 健康
REM   3. mvnw spring-boot:run -pl platform-admin
REM ============================================================
setlocal

set "BASE_DIR=%~dp0"
if "%BASE_DIR:~-1%"=="\" set "BASE_DIR=%BASE_DIR:~0,-1%"

set "JAVA_HOME=C:\Users\%USERNAME%\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.11.10-hotspot"
echo [start-dev] JAVA_HOME=%JAVA_HOME%

echo [start-dev] 启动 Docker Compose...
docker compose up -d
if errorlevel 1 (
    echo [start-dev] Docker Compose 启动失败,请检查 Docker Desktop 是否运行
    exit /b 1
)

echo [start-dev] 等待 PostgreSQL 健康检查通过...
:waitpg
docker exec ai-drama-postgres pg_isready -U postgres -d ai_drama >nul 2>&1
if errorlevel 1 (
    timeout /t 2 /nobreak >nul
    goto waitpg
)
echo [start-dev] PostgreSQL 就绪

echo [start-dev] 启动 Spring Boot 后端(platform-admin)...
call "%BASE_DIR%\mvnw.cmd" -pl platform-admin -am spring-boot:run

endlocal
