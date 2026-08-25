@echo off
REM 清理构建产物
chcp 65001 >nul
cd /d "%~dp0"
echo 清理中...
call gradlew.bat clean --no-daemon
if exist app\build rmdir /s /q app\build
echo 清理完成
pause
