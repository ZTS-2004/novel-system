@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo   Novel System - Docker Deploy Script
echo ========================================

if "%1"=="" goto usage
if "%1"=="start" goto start
if "%1"=="stop" goto stop
if "%1"=="restart" goto restart
if "%1"=="build" goto build
if "%1"=="logs" goto logs
goto usage

:start
echo [INFO] Starting Docker deployment...

if not exist .env (
    echo [WARN] .env file not found, creating from .env.example...
    if exist .env.example (
        copy .env.example .env >nul
        echo [INFO] .env file created. Please edit it with your configuration.
    ) else (
        echo [ERROR] .env.example not found.
        exit /b 1
    )
)

docker-compose up -d --build
if errorlevel 1 (
    echo [ERROR] Docker deployment failed.
    exit /b 1
)

echo [INFO] Waiting for services to start...
timeout /t 10 /nobreak >nul

echo [INFO] Service status:
docker-compose ps

echo.
echo ========================================
echo   Deployment completed!
echo ========================================
echo   Frontend:    http://localhost
echo   Backend API: http://localhost:8103/api
echo   Druid:       http://localhost:8103/api/druid
echo ========================================
goto end

:stop
echo [INFO] Stopping services...
docker-compose down
echo [INFO] Services stopped.
goto end

:restart
call :stop
call :start
goto end

:build
echo [INFO] Building backend JAR package...
cd backend
call mvn clean package -DskipTests
cd ..

echo [INFO] Building frontend static files...
cd frontend
call npm install
call npm run build
cd ..

echo [INFO] Build completed.
goto end

:logs
docker-compose logs -f
goto end

:usage
echo Usage: %0 {start^|stop^|restart^|build^|logs}
echo.
echo Commands:
echo   start   - Build and start all services
echo   stop    - Stop all services
echo   restart - Restart all services
echo   build   - Build backend JAR and frontend static files
echo   logs    - View service logs
exit /b 1

:end
endlocal
