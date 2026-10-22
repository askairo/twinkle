@echo off
echo.
echo [信息] 展示分支信息并拉取最新代码
echo.
REM 设置目标目录
set "TARGET_DIR=C:\Users\admin\ideaworkspace\znder-erp-api\bin"

REM 切换到目标目录
cd /d %TARGET_DIR%

REM 分支信息
git branch

REM 执行 git pull 命令
git pull

pause