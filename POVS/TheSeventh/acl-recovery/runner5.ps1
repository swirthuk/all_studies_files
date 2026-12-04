$ErrorActionPreference = 'Stop'
$root  = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery'
$exe   = Join-Path $root 'probe-build\probe.exe'
$trace = Join-Path $root 'runner-trace.txt'
function T([string]$m) { Add-Content -Path $trace -Value "$(Get-Date -Format HH:mm:ss.fff) $m" -Encoding UTF8 }
Set-Content -Path $trace -Value "start" -Encoding UTF8

Add-Type -Namespace Laba -Name P -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)] public struct SCROLLINFO { public uint cbSize; public uint fMask; public int nMin; public int nMax; public uint nPage; public int nPos; public int nTrackPos; }
[DllImport("user32.dll")] public static extern bool GetScrollInfo(IntPtr h, int bar, ref SCROLLINFO si);
[DllImport("user32.dll")] public static extern IntPtr GetDlgItem(IntPtr dlg, int id);
[DllImport("user32.dll", EntryPoint="SendMessageW")] public static extern IntPtr SendMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll", EntryPoint="SendMessageW", CharSet=CharSet.Unicode)] public static extern IntPtr SendMessageText(IntPtr h, uint msg, IntPtr w, System.Text.StringBuilder l);
[DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll", EntryPoint="GetWindowTextW", CharSet=CharSet.Unicode)] public static extern int GetWindowTextW(IntPtr h, System.Text.StringBuilder sb, int n);
'@
T "type loaded"

$p = Start-Process -FilePath $exe -PassThru
$h = [IntPtr]::Zero; $firstCheck = -1; $firstCheckStep = ''
function Mark([string]$step) { if ($script:firstCheck -lt 0) { $script:firstCheck = 1; $script:firstCheckStep = $step } }
function FirstCheck([string]$step) { $c = [Laba.P]::SendMessage($h, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero); if ($c.ToInt64() -ne 0) { $res.Add("BM_GETCHECK first became non-zero at: $step (value=$($c.ToInt64()) )"); $script:found = $true } }
for ($i = 0; $i -lt 100; $i++) {
    Start-Sleep -Milliseconds 150; $p.Refresh()
    if ($p.HasExited) { T "EXITED"; exit 1 }
    if ($p.MainWindowHandle -ne [IntPtr]::Zero) { $h = $p.MainWindowHandle; break }
}
T "hwnd=$h"

$res = New-Object System.Collections.Generic.List[string]
function Txt([IntPtr]$c) { $sb = New-Object System.Text.StringBuilder 256; [void][Laba.P]::GetWindowTextW($c, $sb, 256); $sb.ToString() }

$b1 = Txt ([Laba.P]::GetDlgItem($h, 0))
$r1 = Txt ([Laba.P]::GetDlgItem($h, 1))
$b1300 = Txt ([Laba.P]::GetDlgItem($h, 2598))
$r1300 = Txt ([Laba.P]::GetDlgItem($h, 2599))
$res.Add("caption button1=[$b1] radio1=[$r1] button1300=[$b1300] radio1300=[$r1300]")
$res.Add("caption bytes as seen by user32 (raw='$b1')")
$res.Add("UNICODE 2nd char code = $([int][char]($b1.ToCharArray()[1]))")

function Snapshot([string]$when) {
    $c1 = [Laba.P]::SendMessage([Laba.P]::GetDlgItem($h, 1), 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero); $res.Add("${when} [radio1 BM_GETCHECK=$($c1.ToInt64())]")

    $pressed = @(); $checked = @()
    for ($id = 0; $id -le 2599; $id++) {
        $c = [Laba.P]::GetDlgItem($h, $id); if ($c -eq [IntPtr]::Zero) { continue }
        if (($id % 2) -eq 0) {
            # BS_PUSHBUTTON: BM_GETSTATE reflects frame state after mouse click, BM_GETCHECK the check state the code sets
            $st = [Laba.P]::SendMessage($c, 0x00F3, [IntPtr]::Zero, [IntPtr]::Zero)   # BM_GETSTATE
            $ck = [Laba.P]::SendMessage($c, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)   # BM_GETCHECK
            if (($ck.ToInt64() -ne 0)) { $pressed += $id }
        } else {
            $ck = [Laba.P]::SendMessage($c, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)
            if ($ck.ToInt64() -eq 1) { $checked += $id }
        }
    }
    $res.Add("${when}: buttons with BM_GETCHECK=1 (assigned-pressed) = [$($pressed -join ',')]; radios checked=[$($checked -join ',')]")
}
Snapshot 'initial'
T "snapshot 1"

function Click([int]$id) { [void][Laba.P]::SendMessage($h, 0x0111, [IntPtr]$id, [IntPtr][Laba.P]::GetDlgItem($h, $id)); Start-Sleep -Milliseconds 150 }

Click 5;  Snapshot 'after radio id=5'
Click 4;  Snapshot 'after clicking button id=4'
Click 2000; Snapshot 'after clicking button id=2000'
Click 2001; Snapshot 'after clicking radio id=2001'
Click 2598; Snapshot 'after clicking last button id=2598'
Click 2599; Snapshot 'after clicking last radio id=2599'
Click 0; Snapshot 'after clicking button id=0 (already pressed)'
T "snapshots done"

$s = New-Object Laba.P+SCROLLINFO; $s.cbSize = 28; $s.fMask = 0x17
[void][Laba.P]::GetScrollInfo($h, 1, [ref]$s)
$res.Add("scroll initial min=$($s.nMin) max=$($s.nMax) page=$($s.nPage) pos=$($s.nPos)")
Start-Sleep -Milliseconds 300
foreach ($cmd in 1, 2, 2, 2, 2, 2, 2, 2) { [void][Laba.P]::PostMessage($h, 0x0115, [IntPtr]$cmd, [IntPtr]::Zero); Start-Sleep -Milliseconds 100 }
$s.fMask = 0x3; [void][Laba.P]::GetScrollInfo($h, 1, [ref]$s)
$res.Add("scroll after LINEUP+7xPAGEDOWN pos=$($s.nPos)")
[void][Laba.P]::PostMessage($h, 0x0115, [IntPtr]3, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
[void][Laba.P]::GetScrollInfo($h, 1, [ref]$s); $res.Add("scroll after 1xPAGEUP pos=$($s.nPos)")
[void][Laba.P]::PostMessage($h, 0x0115, [IntPtr]7, [IntPtr]::Zero); Start-Sleep -Milliseconds 200
[void][Laba.P]::GetScrollInfo($h, 1, [ref]$s); $res.Add("scroll after BOTTOM pos=$($s.nPos) max=$($s.nMax)")
T "scroll done"

[void][Laba.P]::PostMessage($h, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
Start-Sleep -Milliseconds 800
$p.Refresh()
$res.Add("closed exited=$($p.HasExited) code=$(if ($p.HasExited) { $p.ExitCode } else { 'n/a' })")
if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force }

$res | Set-Content -Path (Join-Path $root 'original-behavior.txt') -Encoding UTF8
T "report written"

