$ErrorActionPreference = 'Stop'
$root = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery'
$exe = Join-Path $root 'probe-build\probe.exe'
$probeLog = Join-Path $root 'probe-create.txt'
$report = Join-Path $root 'original-behavior.txt'
'start' | Set-Content $probeLog -Encoding UTF8
Add-Content $probeLog "exe exists=$(Test-Path $exe) args=$args" -Encoding UTF8
Start-Process -FilePath $exe -ArgumentList $args
Add-Content $probeLog 'ui process returned' -Encoding UTF8
