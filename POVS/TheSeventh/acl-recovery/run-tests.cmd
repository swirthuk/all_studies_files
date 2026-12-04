@echo off
set LOG=D:\All_studies_files\POVS\TheSeventh\acl-recovery\engine.txt
echo start %DATE% %TIME% > "%LOG%"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "D:\All_studies_files\POVS\TheSeventh\acl-recovery\test-runner.ps1" >> "%LOG%" 2>&1
echo engine_exit=%ERRORLEVEL% >> "%LOG%"
