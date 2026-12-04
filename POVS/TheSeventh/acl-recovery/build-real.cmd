@echo off
set LOG=D:\All_studies_files\POVS\TheSeventh\acl-recovery\real-build.txt
call "C:\Program Files\Microsoft Visual Studio\18\Community\VC\Auxiliary\Build\vcvars64.bat" >nul 2>&1
cd /d "D:\All_studies_files\POVS\TheSeventh\Laba7"
echo === real project sources, project flags, /W4 /WX === > "%LOG%"
rc /nologo /fo "D:\All_studies_files\POVS\TheSeventh\acl-recovery\build\Laba7.real.res" Laba7.rc >> "%LOG%" 2>&1
if errorlevel 1 (echo RC_FAILED>> "%LOG%" & exit /b 1)
cl /nologo /W4 /WX /EHsc /std:c++17 /DUNICODE /D_UNICODE /D_WINDOWS /D_DEBUG /MTd /Od /c /Fo"D:\All_studies_files\POVS\TheSeventh\acl-recovery\build\real.obj" Laba7.cpp >> "%LOG%" 2>&1
if errorlevel 1 (echo CL_FAILED>> "%LOG%" & exit /b 2)
link /nologo /SUBSYSTEM:WINDOWS /OUT:"D:\All_studies_files\POVS\TheSeventh\acl-recovery\build\Laba7.real.exe" "D:\All_studies_files\POVS\TheSeventh\acl-recovery\build\real.obj" "D:\All_studies_files\POVS\TheSeventh\acl-recovery\build\Laba7.real.res" user32.lib gdi32.lib >> "%LOG%" 2>&1
if errorlevel 1 (echo LINK_FAILED>> "%LOG%" & exit /b 3)
echo BUILD_OK>> "%LOG%"
