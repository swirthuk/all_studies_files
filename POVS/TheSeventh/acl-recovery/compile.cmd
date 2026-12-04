@echo off
set SRC=D:\All_studies_files\POVS\TheSeventh\acl-recovery\final-draft2.cpp
set OUT=D:\All_studies_files\POVS\TheSeventh\acl-recovery\build
set LOG=D:\All_studies_files\POVS\TheSeventh\acl-recovery\cl.txt
call "C:\Program Files\Microsoft Visual Studio\18\Community\VC\Auxiliary\Build\vcvars64.bat" >nul 2>&1
if not exist "%OUT%" mkdir "%OUT%"
echo === build start === > "%LOG%"
cd /d "%OUT%"
rc /nologo /fo "%OUT%\Laba7.res" "D:\All_studies_files\POVS\TheSeventh\Laba7\Laba7.rc" >> "%LOG%" 2>&1
if errorlevel 1 (echo RC_FAILED>> "%LOG%" & exit /b 1)
cl /nologo /W4 /WX /EHsc /std:c++17 /DUNICODE /D_UNICODE /D_WINDOWS /MTd /Od /I"D:\All_studies_files\POVS\TheSeventh\Laba7" /c "%SRC%" /Fo"%OUT%\Laba7.obj" >> "%LOG%" 2>&1
if errorlevel 1 (echo CL_FAILED>> "%LOG%" & exit /b 2)
link /nologo /SUBSYSTEM:WINDOWS /OUT:"%OUT%\Laba7.exe" "%OUT%\Laba7.obj" "%OUT%\Laba7.res" user32.lib gdi32.lib >> "%LOG%" 2>&1
if errorlevel 1 (echo LINK_FAILED>> "%LOG%" & exit /b 3)
echo BUILD_OK>> "%LOG%"
