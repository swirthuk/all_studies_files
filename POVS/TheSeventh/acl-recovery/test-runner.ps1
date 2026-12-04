$ErrorActionPreference = 'Stop'
$root  = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery'
$exe   = Join-Path $root 'probe-build\probe.exe'
$report = Join-Path $root 'original-behavior.txt'
$log = New-Object System.Collections.Generic.List[string]

Add-Type -Namespace Laba -Name Probe -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)]
public struct SCROLLINFO { public uint cbSize; public uint fMask; public int nMin; public int nMax; public uint nPage; public int nPos; public int nTrackPos; }
[StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
[DllImport("user32.dll")] public static extern int GetWindowLong(IntPtr h, int i);
[DllImport("user32.dll")] public static extern bool GetScrollInfo(IntPtr h, int bar, ref SCROLLINFO si);
[DllImport("user32.dll")] public static extern IntPtr GetDlgItem(IntPtr dlg, int id);
[DllImport("user32.dll")] public static extern IntPtr SendMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowTextW(IntPtr h, System.Text.StringBuilder sb, int n);
'@

$log.Add("runner started, exe exists=$(Test-Path $exe)")
$p = Start-Process -FilePath $exe -PassThru
$log.Add("exe started pid=$($p.Id)")
$h = [IntPtr]::Zero
for ($i = 0; $i -lt 100; $i++) {
    Start-Sleep -Milliseconds 150
    $p.Refresh()
    if ($p.HasExited) { $log.Add("EXITED during startup, code=$($p.ExitCode)"); break }
    if ($p.MainWindowHandle -ne [IntPtr]::Zero) { $h = $p.MainWindowHandle; break }
}
if ($h -eq [IntPtr]::Zero) { $log -join "`r`n" | Set-Content $report; exit 1 }

function Text([IntPtr]$c) { $sb = New-Object System.Text.StringBuilder 256; [void][Laba.Probe]::GetWindowTextW($c, $sb, 256); $sb.ToString() }
function SI { $s = New-Object Laba.Probe+SCROLLINFO; $s.cbSize = 28; $s.fMask = 0x3; [void][Laba.Probe]::GetScrollInfo($h, 1, [ref]$s); $s }

$log.Add("WS_VSCROLL present: $([bool]([Laba.Probe]::GetWindowLong($h, -16) -band 0x00200000))")
$s = SI
$log.Add("scroll initial: min=$($s.nMin) max=$($s.nMax) pos=$($s.nPos)")

for ($id = 2599; $id -ge 0; $id--) { if ([Laba.Probe]::GetDlgItem($h, $id) -ne [IntPtr]::Zero) { $maxId = $id; break } }
$pairs = [int]([math]::Floor($maxId / 2) + 1)
$log.Add("controls created: last existing id=$maxId -> pairs=$pairs of 1300; address at id 2598=$([Laba.Probe]::GetDlgItem($h,2598)) id 2599=$([Laba.Probe]::GetDlgItem($h,2599))")
$log.Add("last pair texts: button='$(Text ([Laba.Probe]::GetDlgItem($h, $maxId - ($maxId % 2))))' radio='$(Text ([Laba.Probe]::GetDlgItem($h, $maxId - ($maxId % 2) + 1)))'")

function State {
    $pressed = @(); $checked = @()
    for ($id = 0; $id -le $maxId; $id++) {
        $c = [Laba.Probe]::GetDlgItem($h, $id); if ($c -eq [IntPtr]::Zero) { continue }
        if (($id % 2) -eq 0) { if ((([Laba.Probe]::SendMessage($c, 0x00F3, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -band 1) -ne 0) { $pressed += $id } }
        else { if (([Laba.Probe]::SendMessage($c, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -eq 1) { $checked += $id } }
    }
    "pressedButtonIds=[$($pressed -join ',')] checkedRadioIds=[$($checked -join ',')]"
}

$log.Add("initial: $(State)")
$lastEven = $maxId - ($maxId % 2)
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]($lastEven + 1), [IntPtr][Laba.Probe]::GetDlgItem($h, $lastEven + 1))
Start-Sleep -Milliseconds 300
$log.Add("after clicking LAST radio id=$($lastEven+1): $(State)")
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]($lastEven), [IntPtr][Laba.Probe]::GetDlgItem($h, $lastEven))
Start-Sleep -Milliseconds 300
$log.Add("after clicking LAST button id=${lastEven}: $(State)")
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]1, [IntPtr][Laba.Probe]::GetDlgItem($h, 1))
Start-Sleep -Milliseconds 300
$log.Add("after clicking radio id=1: $(State)")

foreach ($cmd in 1, 2, 2, 2, 2, 2, 2, 2) {
    [void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]$cmd, [IntPtr]::Zero); Start-Sleep -Milliseconds 80
}
$log.Add("scroll after 1x SB_LINEUP + 7x SB_PAGEDOWN: pos=$((SI).nPos) max=$((SI).nMax)")
[void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]3, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
$log.Add("scroll after 1x SB_PAGEUP: pos=$((SI).nPos)")
[void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]7, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
$log.Add("scroll after SB_BOTTOM: pos=$((SI).nPos)")
[void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]6, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
$log.Add("scroll after SB_TOP: pos=$((SI).nPos)")

[void][Laba.Probe]::PostMessage($h, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
Start-Sleep -Milliseconds 800
$p.Refresh()
$log.Add("closed after WM_CLOSE: exited=$($p.HasExited) exitCode=$(if ($p.HasExited) { $p.ExitCode } else { 'n/a' })")
if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force }

$log -join "`r`n" | Set-Content -Path $report -Encoding UTF8
