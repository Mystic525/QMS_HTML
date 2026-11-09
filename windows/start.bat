@echo off
REM QMS server launcher (Windows). Runs windows\start.ps1 with the execution policy bypassed.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start.ps1"
