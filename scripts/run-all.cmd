@echo off
rem Windows wrapper: runs scripts/run-all.sh with Git Bash. Usage: scripts\run-all.cmd [--docker ^| --down]
setlocal
set "GITBASH=%ProgramFiles%\Git\bin\bash.exe"
if not exist "%GITBASH%" (
  echo Git Bash not found. Install Git for Windows or use docker compose directly: docker compose --profile full up -d --build
  exit /b 1
)
"%GITBASH%" "%~dp0run-all.sh" %*
