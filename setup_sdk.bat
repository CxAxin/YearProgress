@echo off
REM ============================================================
REM 一键自动下载并安装 Android SDK cmdline-tools
REM 不需要装 Android Studio, 不需要手工配置
REM ============================================================
setlocal
chcp 65001 >nul
cd /d "%~dp0"

set "SDK_DIR=C:\Android\Sdk"
set "TOOLS_DIR=%SDK_DIR%\cmdline-tools\latest"
set "DOWNLOAD_URL=https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip"
set "ZIP=%TEMP%\cmdline-tools.zip"

echo.
echo ============================================
echo   Android SDK 自动安装脚本
echo ============================================
echo.
echo 安装路径: %SDK_DIR%
echo.

if not exist "%TOOLS_DIR%\bin\sdkmanager.bat" (
    echo [1/4] 下载 cmdline-tools (大约 150MB)...
    echo      URL: %DOWNLOAD_URL%
    echo.

    REM 尝试用 PowerShell 下载
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%DOWNLOAD_URL%' -OutFile '%ZIP%' -UseBasicParsing } catch { Write-Host 'PowerShell 下载失败:'; Write-Host $_.Exception.Message; exit 1 }"
    if !ERRORLEVEL! neq 0 (
        echo.
        echo PowerShell 下载失败, 尝试用 curl...
        curl -L -o "%ZIP%" "%DOWNLOAD_URL%"
        if !ERRORLEVEL! neq 0 (
            echo [X] 下载失败, 请检查网络或手动下载
            pause
            exit /b 1
        )
    )

    echo [2/4] 解压 cmdline-tools...
    if not exist "%SDK_DIR%\cmdline-tools" mkdir "%SDK_DIR%\cmdline-tools"
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "Expand-Archive -Path '%ZIP%' -DestinationPath '%SDK_DIR%\cmdline-tools' -Force"
    if !ERRORLEVEL! neq 0 (
        echo [X] 解压失败
        pause
        exit /b 1
    )

    REM cmdline-tools 解压后是 cmdline-tools\cmdline-tools\...
    REM 需要重命名成 cmdline-tools\latest\...
    if exist "%SDK_DIR%\cmdline-tools\cmdline-tools" (
        if exist "%SDK_DIR%\cmdline-tools\latest" rmdir /s /q "%SDK_DIR%\cmdline-tools\latest"
        ren "%SDK_DIR%\cmdline-tools\cmdline-tools" "latest"
    )

    del /q "%ZIP%"
) else (
    echo [1/4] cmdline-tools 已存在, 跳过下载
)

echo [3/4] 设置环境变量 ANDROID_HOME...
setx ANDROID_HOME "%SDK_DIR%" /M
if !ERRORLEVEL! neq 0 (
    echo [..] 写入用户级环境变量...
    setx ANDROID_HOME "%SDK_DIR%"
)
set "ANDROID_HOME=%SDK_DIR%"
echo       ANDROID_HOME = %ANDROID_HOME%

echo [4/4] 接受 license + 装 platform 34 + build-tools...
set "SDKMANAGER=%TOOLS_DIR%\bin\sdkmanager.bat"
call "%SDKMANAGER%" --licenses <nul
call "%SDKMANAGER%" "platforms;android-34" "build-tools;34.0.0" "platform-tools"
if !ERRORLEVEL! neq 0 (
    echo [X] SDK 组件安装失败
    pause
    exit /b 1
)

echo.
echo ============================================
echo   安装完成! √
echo ============================================
echo.
echo 接下来:
echo   1. 关掉本命令行窗口, 重新打开一个新的
echo   2. 双击本目录的 build.bat 开始编译
echo.
echo 或者直接在当前窗口继续: 关闭后重新运行 build.bat
echo.
pause
