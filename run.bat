@echo off
setlocal
set "MVN=%~dp0..\tools\maven\bin\mvn.cmd"
if not exist "%MVN%" (
  set "MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.3\plugins\maven\lib\maven3\bin\mvn.cmd"
)
cd /d "%~dp0.."
call "%MVN%" clean javafx:run
pause
