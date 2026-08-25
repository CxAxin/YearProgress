@echo off
REM ============================================================
REM 一键安装到手机 (需要已装 Android SDK + 手机开 USB 调试)
REM ============================================================
chcp 65001 >nul
cd /d "%~dp0"

set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=C:\Android\Sdk\platform-tools\adb.exe"

set "APK=app\build\outputs\apk\debug\app-debug.apk"
if not exist "%APK%" (
    echo [X] 找不到 APK: %APK%
    echo     请先双击 build.bat 完成编译
    pause
    exit /b 1
)

echo.
echo 请确保手机满足以下条件:
echo   1. 用 USB 数据线连接到电脑(有的线只能充电,要换能传数据的)
echo   2. 已开启 "开发者选项" + "USB 调试"
echo        (设置 -> 关于手机 -> 连点 "版本号" 7 次开启开发者模式)
echo   3. 手机弹出的 "是否允许 USB 调试" 已点 "确定"
echo.
echo 按任意键开始安装...
pause >nul

echo.
echo [1/2] 检测已连接设备...
"%ADB%" devices

echo.
echo [2/2] 安装 APK...
"%ADB%" install -r "%APK%"

if %ERRORLEVEL%==0 (
    echo.
    echo ============================================
    echo   安装成功! √
    echo ============================================
    echo.
    echo 接下来去桌面:
    echo   长按空白处 -> 小组件 -> 找到 "YearProgress · 年度进度" -> 拖到桌面
    echo.
) else (
    echo.
    echo [X] 安装失败, 常见原因:
    echo     - 手机没授权 USB 调试 (重新插线, 手机上点确定)
    echo     - 数据线只能充电不能传数据 (换根线)
    echo     - 没开 "USB 调试" (去开发者选项里打开)
    echo     - 电脑没识别到手机 (换 USB 口 / 装手机驱动)
    echo.
)
pause
