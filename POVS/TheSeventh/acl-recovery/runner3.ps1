$ErrorActionPreference = 'Stop'
$root = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery'
$exe  = Join-Path $root 'probe-build\probe.exe'
$trace = Join-Path $root 'runner-trace.txt'
function T([string]$m) { Add-Content -Path $trace -Value "$(Get-Date -Format HH:mm:ss.fff) $m" -Encoding UTF8 }
Set-Content -Path $trace -Value "start" -Encoding UTF8

Add-Type -Namespace Laba -Name Probe -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)]
public struct SCROLLINFO { public uint cbSize; public uint fMask; public int nMin; public int nMax; public uint nPage; public int nPos; public int nTrackPos; }
[DllImport("user32.dll", EntryPoint="GetWindowLongW")] public static extern int GetWindowLong(IntPtr h, int i);
[DllImport("user32.dll")] public static extern bool GetScrollInfo(IntPtr h, int bar, ref SCROLLINFO si);
[DllImport("user32.dll")] public static extern IntPtr GetDlgItem(IntPtr dlg, int id);
[DllImport("user32.dll")] public static extern IntPtr SendMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll", EntryPoint="GetWindowTextW", CharSet=CharSet.Unicode)] public static extern int GetWindowTextW(IntPtr h, System.Text.StringBuilder sb, int n);
[DllImport("user32.dll")] public static extern IntPtr SendMessageW(IntPtr h, uint msg, IntPtr w, System.Text.StringBuilder l);
[DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);
[DllImport("user32.dll")] public static extern bool UpdateWindow(IntPtr h);
'@
T "type loaded"

$p = Start-Process -FilePath $exe -PassThru
$h = [IntPtr]::Zero
for ($i = 0; $i -lt 100; $i++) {
    Start-Sleep -Milliseconds 150; $p.Refresh()
    if ($p.HasExited) { T "EXITED"; exit 1 }
    if ($p.MainWindowHandle -ne [IntPtr]::Zero) { $h = $p.MainWindowHandle; break }
}
T "hwnd=$h"

$res = New-Object System.Collections.Generic.List[string]
$translated = New-Object System.Collections.Generic.List[string]

function Text([IntPtr]$c) {
    $sb = New-Object System.Text.StringBuilder 256
    [void][Laba.Probe]::GetWindowTextW($c, $sb, 256)
    # recover the UTF-16 bytes the ANSI buffer actually contains (little endian pairs)
    $b = [Text.Encoding]::Unicode.GetBytes($sb.ToString())
    for ($i = 0; $i -lt [math]::Min($b.Length, 30); $i += 2) { if ($b[$i+1] -ne 0) { [void]$translated.Add($b[$i]) } }
    $latin = -join ($b | ForEach-Object { [char]$_ })
    $cp1251 = [Text.Encoding]::GetEncoding(1251).GetString($b)
    return @{ raw = $sb.ToString(); cp1251 = $cp1251 }
}
function Tracked([IntPtr]$c) { $t = Text $c; foreach ($x in $t.ToArray()) { } ; return $t }

$t1 = Text ([Laba.Probe]::GetDlgItem($h, 0))
$res.Add("button 1 raw='$($t1.raw)' as-cp1251='$($t1.cp1251)'")
$t2 = Text ([Laba.Probe]::GetDlgItem($h, 1))
$res.Add("radio 1 raw='$($t2.raw)' as-cp1251='$($t2.cp1251)'")
$translated.Clear()

function Snapshot([string]$when) {
    $pressed = @(); $checked = @()
    for ($id = 0; $id -le 2599; $id++) {
        $c = [Laba.Probe]::GetDlgItem($h, $id); if ($c -eq [IntPtr]::Zero) { continue }
        if (($id % 2) -eq 0) { if ((([Laba.Probe]::SendMessage($c, 0x00F3, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -band 1) -ne 0) { $pressed += $id } }
        else { if (([Laba.Probe]::SendMessage($c, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -eq 1) { $checked += $id } }
    }
    $res.Add("${when}: pressed=[$($pressed -join ',')] checked=[$($checked -join ',')]")
}
Snapshot 'initial'
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]3, [IntPtr][Laba.Probe]::GetDlgItem($h, 3)); Start-Sleep -Milliseconds 200
Snapshot 'after clicking radio id=3'
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]2, [IntPtr][Laba.Probe]::GetDlgItem($h, 2)); Start-Sleep -Milliseconds 200
Snapshot 'after clicking button id=2'
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]2001, [IntPtr][Laba.Probe]::GetDlgItem($h, 2001)); Start-Sleep -Milliseconds 200
Snapshot 'after clicking radio id=2001'
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]2599, [IntPtr][Laba.Probe]::GetDlgItem($h, 2599)); Start-Sleep -Milliseconds 200
Snapshot 'after clicking LAST radio id=2599'
T "snapshots done"

$s = New-Object Laba.Probe+SCROLLINFO; $s.cbSize = 28; $s.fMask = 0x17
[void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s)
$res.Add("scroll initial min=$($s.nMin) max=$($s.nMax) page=$($s.nPage) pos=$($s.nPos)")
$res.Add("WS_VSCROLL=$([bool]([Laba.Probe]::GetWindowLong($h, -16) -band 0x00200000))")

Start-Sleep -Milliseconds 300
foreach ($cmd in 1, 2, 2, 2, 2, 2, 2, 2) { [void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]$cmd, [IntPtr]::Zero); Start-Sleep -Milliseconds 100 }
$s.fMask = 0x3; [void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s)
$res.Add("scroll after LINEUP+7xPAGEDOWN: pos=$($s.nPos)")
[void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]3, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
[void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s); $res.Add("scroll after 1xPAGEUP: pos=$($s.nPos)")
[void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]7, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
[void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s); $res.Add("scroll after BOTTOM: pos=$($s.nPos)")
T "scroll done"

[void][Laba.Probe]::PostMessage($h, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
Start-Sleep -Milliseconds 800
$p.Refresh()
$res.Add("closed exited=$($p.HasExited) code=$(if ($p.HasExited) { $p.ExitCode } else { 'n/a' })")
if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force }

$res | Set-Content -Path (Join-Path $root 'original-behavior.txt') -Encoding UTF8
T "report written"
