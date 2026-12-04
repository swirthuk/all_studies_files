@echo off
call "C:\Program Files\Microsoft Visual Studio\18\Community\VC\Auxiliary\Build\vcvars64.bat" >nul 2>&1
cd /d "D:\All_studies_files\POVS\TheSeventh\acl-recovery\probe-build"
cl /nologo /W0 /EHsc /D_WINDOWS /MTd /Od /I"D:\All_studies_files\POVS\TheSeventh\Laba7" /Fe:"D:\All_studies_files\POVS\TheSeventh\acl-recovery\probe-build\probe.exe" /Fo:"D:\All_studies_files\POVS\TheSeventh\acl-recovery\probe-build\\" "D:\All_studies_files\POVS\TheSeventh\acl-recovery\probe.cpp" user32.lib gdi32.lib
if errorlevel 1 (echo COMPILE_FAILED) else (echo PROBE_BUILT)
