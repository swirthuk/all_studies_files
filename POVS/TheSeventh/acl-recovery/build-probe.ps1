$ErrorActionPreference = 'Stop'
$root = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery'
$src  = Join-Path $root 'probe.cpp'
$out  = Join-Path $root 'probe-build'
New-Item -ItemType Directory -Force -Path $out | Out-Null

$bat = @"
@echo off
call "C:\Program Files\Microsoft Visual Studio\18\Community\VC\Auxiliary\Build\vcvars64.bat" >nul 2>&1
cd /d "$out"
cl /nologo /W0 /EHsc /D_WINDOWS /MTd /Od /I"D:\All_studies_files\POVS\TheSeventh\Laba7" /Fe:"$out\probe.exe" /Fo:"$out\\" "$src" user32.lib gdi32.lib
if errorlevel 1 (echo COMPILE_FAILED) else (echo PROBE_BUILT)
"@
$batPath = Join-Path $root 'build-probe.cmd'
Set-Content -Path $batPath -Value $bat -Encoding ASCII
$o = cmd /c "`"$batPath`"" 2>&1
($o -join "`r`n") | Set-Content -Path (Join-Path $root 'build-console.txt') -Encoding UTF8
"probe.exe: $(Test-Path (Join-Path $out 'probe.exe'))"
