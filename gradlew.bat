@echo off
setlocal
set GRADLE_VERSION=8.11.1
set DIST_DIR=%USERPROFILE%\.gradle\manual-wrapper\gradle-%GRADLE_VERSION%
set ZIP_FILE=%USERPROFILE%\.gradle\manual-wrapper\gradle-%GRADLE_VERSION%-bin.zip
if not exist "%DIST_DIR%\bin\gradle.bat" (
  if not exist "%USERPROFILE%\.gradle\manual-wrapper" mkdir "%USERPROFILE%\.gradle\manual-wrapper"
  echo Downloading Gradle %GRADLE_VERSION% ...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%ZIP_FILE%'"
  if errorlevel 1 exit /b 1
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%ZIP_FILE%' -DestinationPath '%USERPROFILE%\.gradle\manual-wrapper' -Force"
  if errorlevel 1 exit /b 1
)
call "%DIST_DIR%\bin\gradle.bat" %*
exit /b %ERRORLEVEL%
