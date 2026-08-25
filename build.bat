@echo off
REM ============================================================
REM YearProgress Android 小部件 - 双击即用编译脚本
REM ============================================================
REM
REM 第一次运行前需要:
REM   1. 安装 JDK 17 (https://adoptium.net/temurin/releases/?version=17)
REM      安装时勾选 "Set JAVA_HOME" 和 "Add to PATH"
REM   2. 安装 Android SDK cmdline-tools, 设置环境变量 ANDROID_HOME
REM      推荐路径: C:\Android\Sdk
REM      cmdline-tools 放到: %ANDROID_HOME%\cmdline-tools\latest\
REM
REM 编译产物: app\build\outputs\apk\debug\app-debug.apk
REM 把这个 APK 拷到手机点击安装即可
REM ============================================================

setlocal enabledelayedexpansion
chcp 65001 >nul
cd /d "%~dp0"

echo.
echo ============================================
echo   YearProgress 小部件 - 编译脚本
echo ============================================
echo.

REM ---------- 1. 检查 JDK ----------
echo [1/5] 检查 JDK...
where java >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo [X] 找不到 java 命令
    echo     请先安装 JDK 17: https://adoptium.net/temurin/releases/?version=17
    echo     安装时勾选 "Set JAVA_HOME" 和 "Add to PATH"
    pause
    exit /b 1
)
for /f "tokens=3" %%i in ('java -version 2^>^&1 ^| findstr /i "version"') do set JAVA_VER=%%i
echo [√] JDK 版本: %JAVA_VER%

REM ---------- 2. 检查 ANDROID_HOME ----------
echo [2/5] 检查 Android SDK...
if "%ANDROID_HOME%"=="" (
    if "%ANDROID_SDK_ROOT%"=="" (
        echo [X] 未设置 ANDROID_HOME 或 ANDROID_SDK_ROOT
        echo.
        echo     请先安装 Android SDK 命令行工具:
        echo     1. 下载: https://developer.android.com/studio ^#command-line-tools-only
        echo     2. 解压到例如 C:\Android\Sdk\cmdline-tools\latest\
        echo     3. 设置环境变量 ANDROID_HOME=C:\Android\Sdk
        echo     4. 重启命令行 / 电脑, 再双击本脚本
        echo.
        echo     或者运行本目录下的 "setup_sdk.bat" 自动安装到 C:\Android\Sdk
        pause
        exit /b 1
    ) else (
        set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
    )
)
echo [√] ANDROID_HOME = %ANDROID_HOME%

set "SDKMANAGER=%ANDROID_HOME%\cmdline-tools\latest\bin\sdkmanager.bat"
if not exist "%SDKMANAGER%" (
    set "SDKMANAGER=%ANDROID_HOME%\cmdline-tools\bin\sdkmanager.bat"
)
if not exist "%SDKMANAGER%" (
    echo [X] 找不到 sdkmanager.bat
    echo     请确认 cmdline-tools 在 %ANDROID_HOME%\cmdline-tools\latest\ 目录下
    pause
    exit /b 1
)

REM ---------- 3. 检查必要 SDK 组件 ----------
echo [3/5] 检查 SDK 组件 (platform-34, build-tools-34)...
if not exist "%ANDROID_HOME%\platforms\android-34" (
    echo [..] 首次编译, 自动安装 platform-34...
    call "%SDKMANAGER%" "platforms;android-34" 2>nul
    if !ERRORLEVEL! neq 0 (
        echo [X] 安装 platform-34 失败, 请检查网络
        pause
        exit /b 1
    )
)
if not exist "%ANDROID_HOME%\build-tools\34.0.0" (
    echo [..] 首次编译, 自动安装 build-tools-34.0.0...
    call "%SDKMANAGER%" "build-tools;34.0.0" 2>nul
    if !ERRORLEVEL! neq 0 (
        echo [X] 安装 build-tools-34.0.0 失败, 请检查网络
        pause
        exit /b 1
    )
)
echo [√] SDK 组件已就绪

REM ---------- 4. 接受 license ----------
echo [4/5] 接受 Android SDK licenses...
echo y >nul 2>&1 | call "%SDKMANAGER%" --licenses >nul 2>&1

REM ---------- 5. 开始编译 ----------
echo [5/5] 开始编译 APK...
echo.
call gradlew.bat assembleDebug --no-daemon
if %ERRORLEVEL% neq 0 (
    echo.
    echo [X] 编译失败, 请看上方错误信息
    pause
    exit /b 1
)

echo.
echo ============================================
echo   编译成功! √
echo ============================================
echo.
echo APK 位置: %CD%\app\build\outputs\apk\debug\app-debug.apk
echo.
echo 安装到手机:
echo   1. 把 app-debug.apk 拷到手机 (微信文件/USB/网盘都行)
echo   2. 在手机文件管理里点击这个 APK
echo   3. 同意 "允许安装未知来源应用"
echo   4. 安装完成
echo   5. 长按桌面空白处 -^> 小组件 -^> 找到 "YearProgress" -^> 拖到桌面
echo.
echo.
pause
