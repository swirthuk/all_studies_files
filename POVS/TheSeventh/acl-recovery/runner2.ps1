$ErrorActionPreference = 'Stop'
$root = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery'
$exe  = Join-Path $root 'probe-build\probe.exe'
$trace = Join-Path $root 'runner-trace.txt'
function T([string]$m) { Add-Content -Path $trace -Value "$(Get-Date -Format HH:mm:ss.fff) $m" -Encoding UTF8 }

Set-Content -Path $trace -Value "start $args" -Encoding UTF8
T "trace file ok"

Add-Type -Namespace Laba -Name Probe -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)]
public struct SCROLLINFO { public uint cbSize; public uint fMask; public int nMin; public int nMax; public uint nPage; public int nPos; public int nTrackPos; }
[DllImport("user32.dll")] public static extern int GetWindowLong(IntPtr h, int i);
[DllImport("user32.dll")] public static extern bool GetScrollInfo(IntPtr h, int bar, ref SCROLLINFO si);
[DllImport("user32.dll")] public static extern IntPtr GetDlgItem(IntPtr dlg, int id);
[DllImport("user32.dll")] public static extern IntPtr SendMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowTextW(IntPtr h, System.Text.StringBuilder sb, int n);
'@
T "type loaded"

$p = Start-Process -FilePath $exe -PassThru
T "exe started pid=$($p.Id)"
$h = [IntPtr]::Zero
for ($i = 0; $i -lt 100; $i++) {
    Start-Sleep -Milliseconds 150
    $p.Refresh()
    if ($p.HasExited) { T "EXITED code=$($p.ExitCode)"; exit 1 }
    if ($p.MainWindowHandle -ne [IntPtr]::Zero) { $h = $p.MainWindowHandle; break }
}
T "hwnd=$h"
if ($h -eq [IntPtr]::Zero) { exit 1 }

function Text([IntPtr]$c) { $sb = New-Object System.Text.StringBuilder 256; [void][Laba.Probe]::GetWindowTextW($c, $sb, 256); $sb.ToString() }

$maxId = -1
for ($id = 2599; $id -ge 0; $id--) {
    if ([Laba.Probe]::GetDlgItem($h, $id) -ne [IntPtr]::Zero) { $maxId = $id; break }
}
T "last existing id=$maxId"

$results = New-Object System.Collections.Generic.List[string]
$results.Add("WS_VSCROLL=$([bool]([Laba.Probe]::GetWindowLong($h, -16) -band 0x00200000))")
$s = New-Object Laba.Probe+SCROLLINFO; $s.cbSize = 28; $s.fMask = 0x3
[void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s)
$results.Add("scroll initial min=$($s.nMin) max=$($s.nMax) pos=$($s.nPos)")
$results.Add("button1='$(Text ([Laba.Probe]::GetDlgItem($h,0)))' radio1='$(Text ([Laba.Probe]::GetDlgItem($h,1)))'")
T "basic info collected"

function Snapshot([string]$when) {
    $pressed = @(); $checked = @()
    for ($id = 0; $id -le $maxId; $id++) {
        $c = [Laba.Probe]::GetDlgItem($h, $id); if ($c -eq [IntPtr]::Zero) { continue }
        if (($id % 2) -eq 0) {
            if ((([Laba.Probe]::SendMessage($c, 0x00F3, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -band 1) -ne 0) { $pressed += $id }
        } else {
            if (([Laba.Probe]::SendMessage($c, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -eq 1) { $checked += $id }
        }
    }
    $results.Add("${when}: pressed=[$($pressed -join ',')] checked=[$($checked -join ',')]")
}
Snapshot 'initial'
T "snapshot 1"

[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]3, [IntPtr][Laba.Probe]::GetDlgItem($h, 3))
Start-Sleep -Milliseconds 300
Snapshot 'after clicking radio id=3'
T "snapshot 2"

[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]2, [IntPtr][Laba.Probe]::GetDlgItem($h, 2))
Start-Sleep -Milliseconds 300
Snapshot 'after clicking button id=2'
T "snapshot 3"

[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]2001, [IntPtr][Laba.Probe]::GetDlgItem($h, 2001))
Start-Sleep -Milliseconds 300
Snapshot 'after clicking radio id=2001 (near end)'
T "snapshot 4"

$cmds = @(1, 2, 2, 2, 2, 2, 2, 2)
foreach ($cmd in $cmds) { [void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]$cmd, [IntPtr]::Zero); Start-Sleep -Milliseconds 80 }
[void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s)
$results.Add("scroll after 1x LINEUP + 7x PAGEDOWN: pos=$($s.nPos) max=$($s.nMax)")
[void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]3, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
[void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s)
$results.Add("scroll after 1x PAGEUP: pos=$($s.nPos)")
[void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]7, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
[void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s)
$results.Add("scroll after BOTTOM: pos=$($s.nPos)")
T "scroll done"

[void][Laba.Probe]::PostMessage($h, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
Start-Sleep -Milliseconds 800
$p.Refresh()
$results.Add("closed: exited=$($p.HasExited) exitCode=$(if ($p.HasExited) { $p.ExitCode } else { 'n/a' })")
if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force }

$results | Set-Content -Path (Join-Path $root 'original-behavior.txt') -Encoding UTF8
T "report written"
