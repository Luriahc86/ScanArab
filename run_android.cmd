@echo off
setlocal EnableExtensions

set "FRONTEND_DIR=%~dp0frontend"
set "ADB_EXE="

if defined ANDROID_HOME if exist "%ANDROID_HOME%\platform-tools\adb.exe" set "ADB_EXE=%ANDROID_HOME%\platform-tools\adb.exe"
if not defined ADB_EXE if defined ANDROID_SDK_ROOT if exist "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" set "ADB_EXE=%ANDROID_SDK_ROOT%\platform-tools\adb.exe"
if not defined ADB_EXE if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" set "ADB_EXE=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not defined ADB_EXE for %%I in (adb.exe) do set "ADB_EXE=%%~$PATH:I"

if not defined ADB_EXE (
    echo ADB tidak ditemukan. Install Android Studio beserta Android SDK Platform-Tools,
    echo lalu jalankan emulator atau hubungkan HP via USB/Wi-Fi debugging. Jika SDK ada di lokasi khusus,
    echo atur ANDROID_HOME ke folder SDK tersebut.
    exit /b 1
)
if not defined ANDROID_HOME for %%I in ("%ADB_EXE%") do for %%J in ("%%~dpI..") do set "ANDROID_HOME=%%~fJ"
if not exist "%FRONTEND_DIR%\gradlew.bat" (
    echo Gradle wrapper tidak ditemukan di "%FRONTEND_DIR%".
    exit /b 1
)

if not defined JAVA_HOME if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
where java >nul 2>&1
if errorlevel 1 if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Java tidak ditemukan. Install Android Studio atau atur JAVA_HOME ke JDK 17 atau lebih baru.
    exit /b 1
)

"%ADB_EXE%" get-state >nul 2>&1
if errorlevel 1 (
    echo Jalankan satu Android Emulator atau pair satu HP via USB/Wi-Fi debugging.
    "%ADB_EXE%" devices
    exit /b 1
)

"%ADB_EXE%" reverse tcp:8001 tcp:8001
if errorlevel 1 (
    echo Gagal menghubungkan port backend 8001 ke perangkat Android.
    exit /b 1
)

pushd "%FRONTEND_DIR%"
call gradlew.bat :app:installDebug "-PSCANARAB_API_URL=http://127.0.0.1:8001/api/v1/"
set "GRADLE_EXIT=%ERRORLEVEL%"
popd
if not "%GRADLE_EXIT%"=="0" exit /b %GRADLE_EXIT%

"%ADB_EXE%" shell am start -n com.example.siarab.debug/com.example.siarab.MainActivity
if errorlevel 1 exit /b 1

echo Aplikasi ScanArab sudah dibuka di Android.
