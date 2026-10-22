@echo off
setlocal enabledelayedexpansion

REM ================== 配置区 ==================
set "BASE_DIR=%~dp0"
set "LOCK_FILE=%TEMP%\auto_update.lock"
set "LOG_FILE=%BASE_DIR%auto_update.log"
set "JAR_NAME=znder-admin.jar"
set "RUN_SCRIPT=%BASE_DIR%run-service.bat"
set "BRANCH=dev"

echo ================================================== >> "%LOG_FILE%"
echo [%DATE% %TIME%] Auto update started >> "%LOG_FILE%"

REM ================== 防止并发执行 ==================
if exist "%LOCK_FILE%" (
    echo [%DATE% %TIME%] Another instance is running, exiting. >> "%LOG_FILE%"
    exit /b
)
echo > "%LOCK_FILE%"

pushd "%BASE_DIR%" >nul

REM ================== 检查更新 ==================
echo [%DATE% %TIME%] Checking for updates... >> "%LOG_FILE%"
git fetch origin %BRANCH% >> "%LOG_FILE%" 2>&1

for /f %%i in ('git rev-parse HEAD') do set LOCAL_COMMIT=%%i
for /f %%i in ('git rev-parse origin/%BRANCH%') do set REMOTE_COMMIT=%%i

echo [%DATE% %TIME%] Local commit : !LOCAL_COMMIT! >> "%LOG_FILE%"
echo [%DATE% %TIME%] Remote commit: !REMOTE_COMMIT! >> "%LOG_FILE%"

if "!LOCAL_COMMIT!"=="!REMOTE_COMMIT!" (
    echo [%DATE% %TIME%] No updates found. Exiting. >> "%LOG_FILE%"
    del "%LOCK_FILE%" >nul 2>&1
    popd
    endlocal
    exit /b
)

echo [%DATE% %TIME%] Updates found. Proceeding... >> "%LOG_FILE%"

REM ================== 停止旧服务 ==================
echo [%DATE% %TIME%] Stopping old service (!JAR_NAME!)... >> "%LOG_FILE%"

for /f "skip=1 tokens=1" %%i in ('wmic process where "commandline like '%%!JAR_NAME!%%'" get ProcessId') do (
    if not "%%i"=="" (
        echo [%DATE% %TIME%] Killing process PID %%i for !JAR_NAME!... >> "%LOG_FILE%"
        taskkill /PID %%i /F >> "%LOG_FILE%" 2>&1
        if !errorlevel! equ 0 (
            echo [%DATE% %TIME%] Successfully killed PID %%i >> "%LOG_FILE%"
        ) else (
            echo [%DATE% %TIME%] Failed to kill PID %%i >> "%LOG_FILE%"
        )
    )
)

REM ================== 拉取最新代码 ==================
echo [%DATE% %TIME%] Pulling latest code... >> "%LOG_FILE%"
git pull --rebase origin %BRANCH% >> "%LOG_FILE%" 2>&1

REM ================== 启动新服务（非阻塞） ==================
if exist "%RUN_SCRIPT%" (
    echo [%DATE% %TIME%] Starting new service via %RUN_SCRIPT%... >> "%LOG_FILE%"
    start "" "%RUN_SCRIPT%"
) else (
    echo [%DATE% %TIME%] ERROR: %RUN_SCRIPT% not found! >> "%LOG_FILE%"
)

REM ================== 清理锁文件 ==================
del "%LOCK_FILE%" >nul 2>&1

popd >nul
echo [%DATE% %TIME%] Auto update finished >> "%LOG_FILE%"
echo. >> "%LOG_FILE%"
endlocal
