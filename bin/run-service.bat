@echo off
setlocal enabledelayedexpansion
REM ========== All-in-one: git pull -> clean -> package -> run ==========
REM Usage: all-in-one.bat [mode]
REM   mode: fast  (default) = skip tests, parallel build
REM         full           = run tests, single-threaded

set "JAR_NAME=znder-admin.jar"
set "JAVA_OPTS=-Xms256m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED"
set "MAVEN_THREADS=4C"

set "MODE=%~1"
if "%MODE%"=="" set "MODE=fast"

echo ==================================================
echo Starting all-in-one script. Mode: %MODE%
echo %DATE% %TIME%
echo ==================================================

pushd "%~dp0"

echo [1/4] Git pull...
git branch
git pull --rebase

echo [2/4] Maven clean...
cd ..
call mvn clean

echo [3/4] Maven package...
if /I "%MODE%"=="fast" (
    call mvn package -DskipTests -T %MAVEN_THREADS%
) else (
    call mvn package
)

echo [4/4] Running application in admin target directory...
cd /d "%~dp0../znder-admin/target"
if errorlevel 1 (
  echo ERROR: Failed to cd into ../znder-admin/target
  goto end
)

if not exist "%JAR_NAME%" (
  echo ERROR: %JAR_NAME% not found in %CD%
  goto end
)

echo Running %JAR_NAME% ...
java -jar %JAVA_OPTS% "%JAR_NAME%"
if errorlevel 1 (
  echo Application exited with error code %errorlevel%.
  goto end
)

:end
popd
echo.
echo Script finished. Press any key to exit...
pause >nul
