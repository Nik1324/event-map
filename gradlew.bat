@echo off
setlocal
set "VERSION=8.11.1"
set "BASE=%USERPROFILE%\.gradle\eventmap-bootstrap"
set "DIST=%BASE%\gradle-%VERSION%"
if exist "%DIST%\bin\gradle.bat" goto run
if not exist "%BASE%" mkdir "%BASE%"
set "ZIP=%BASE%\gradle-%VERSION%-bin.zip"
if not exist "%ZIP%" (
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip' -OutFile '%ZIP%'"
  if errorlevel 1 exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; Expand-Archive -Path '%ZIP%' -DestinationPath '%BASE%' -Force"
if errorlevel 1 exit /b 1
:run
call "%DIST%\bin\gradle.bat" %*
endlocal
