Add-Type -Namespace Laba -Name Probe -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)]
public struct SCROLLINFO { public uint cbSize; public uint fMask; public int nMin; public int nMax; public uint nPage; public int nPos; public int nTrackPos; }
[DllImport("user32.dll")] public static extern int GetWindowLong(IntPtr h, int i);
[DllImport("user32.dll")] public static extern bool GetScrollInfo(IntPtr h, int bar, ref SCROLLINFO si);
[DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern IntPtr FindWindowEx(IntPtr parent, IntPtr after, string cls, string title);
[DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowText(IntPtr h, System.Text.StringBuilder sb, int n);
[DllImport("user32.dll")] public static extern IntPtr GetDlgItem(IntPtr dlg, int id);
[DllImport("user32.dll")] public static extern IntPtr SendMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll")] public static extern int GetDlgCtrlID(IntPtr h);
[DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
[StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
'@

function Start-Probe([string]$exe) {
    $p = Start-Process -FilePath $exe -PassThru
    for ($i = 0; $i -lt 100; $i++) {
        Start-Sleep -Milliseconds 150
        $p.Refresh()
        if ($p.HasExited) { throw "process exited: $($p.ExitCode)" }
        if ($p.MainWindowHandle -ne [IntPtr]::Zero) { return $p }
    }
    throw 'no main window'
}

function Get-Text([IntPtr]$h) { $sb = New-Object System.Text.StringBuilder 256; [void][Laba.Probe]::GetWindowText($h, $sb, 256); $sb.ToString() }

$exe = 'C:\Users\user\AppData\Local\Temp\dsh-sDzCaE\laba7_probe\probe.exe'
$p = Start-Probe $exe
$h = $p.MainWindowHandle

$si = New-Object Laba.Probe+SCROLLINFO
$si.cbSize = [System.Runtime.InteropServices.Marshal]::SizeOf([type]'Laba.Probe+SCROLLINFO').ToUInt32()
$si.fMask = 0x17
$null = [Laba.Probe]::GetScrollInfo($h, 1, [ref]$si)
"SIZE_INITIAL: min=$($si.nMin) max=$($si.nMax) page=$($si.nPage) pos=$($si.nPos) vscrollStyle=$([bool]([Laba.Probe]::GetWindowLong($h, -16) -band 0x00200000))"

# highest control ID that actually exists
$maxId = -1
for ($id = 0; $id -lt 2600; $id++) { if ([Laba.Probe]::GetDlgItem($h, $id) -ne [IntPtr]::Zero) { $maxId = $id } }
"LAST_EXISTING_ID=$maxId  => pairs created=$([math]::Floor($maxId/2)+1) of 1300"
if ($maxId -lt 2599) {
    $id = $maxId + 1
    while ($id -lt 2600 -and [Laba.Probe]::GetDlgItem($h, $id) -eq [IntPtr]::Zero) { $id++ }
    "next pair absent: id $($maxId+1) and $($maxId+2) -> $([Laba.Probe]::GetDlgItem($h, $maxId+1)) / $([Laba.Probe]::GetDlgItem($h, $maxId+2))"
}

# WM_COMMAND routing quirk: click the last radio (odd id) and see which button row ends up pressed
$lastEven = $maxId - ($maxId % 2)
$lastRadio = [Laba.Probe]::GetDlgItem($h, $lastEven + 1)
$lastButton = [Laba.Probe]::GetDlgItem($h, $lastEven)
"last pair texts: button='$(Get-Text $lastButton)' radio='$(Get-Text $lastRadio)'"

# press the LAST radio via WM_COMMAND BN_CLICKED
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]($lastEven + 1), [IntPtr]$lastRadio)
Start-Sleep -Milliseconds 300
$radioState = [Laba.Probe]::SendMessage($lastRadio, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)   # BM_GETCHECK (for radio)
$btnState   = [Laba.Probe]::SendMessage($lastButton, 0x00F3, [IntPtr]::Zero, [IntPtr]::Zero)  # BM_GETSTATE

# which button is visually pressed? enumerate buttons with BN_PUSHED state
$pressedIds = @()
for ($id = 0; $id -le $maxId; $id += 2) {
    $c = [Laba.Probe]::GetDlgItem($h, $id)
    $st = [Laba.Probe]::SendMessage($c, 0x00F3, [IntPtr]::Zero, [IntPtr]::Zero)
    if (($st -band 0x0001) -ne 0) { $pressedIds += $id }
}
"after clicking last radio (id $($lastEven+1)): last button state=$btnState ; pressed button ids=$($pressedIds -join ',')"

# Now click the LAST BUTTON (id lastEven) - does the label row of that button synchronise?
[void][Laba.Probe]::SendMessage($h, 0x0111, [IntPtr]$lastEven, [IntPtr]$lastButton)
Start-Sleep -Milliseconds 300
$pressedIds2 = @(); $checkedIds = @()
for ($id = 0; $id -le $maxId; $id++) {
    $c = [Laba.Probe]::GetDlgItem($h, $id)
    if ($c -eq [IntPtr]::Zero) { continue }
    if (($id % 2) -eq 0) {
        $st = [Laba.Probe]::SendMessage($c, 0x00F3, [IntPtr]::Zero, [IntPtr]::Zero)
        if (($st -band 0x0001) -ne 0) { $pressedIds2 += $id }
    } else {
        $ck = [Laba.Probe]::SendMessage($c, 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)
        if ($ck -eq 1) { $checkedIds += $id }
    }
}
"after clicking last button (id $lastEven): pressed=$($pressedIds2 -join ',') checked radios=$($checkedIds -join ',')"

# scroll test
function ScrollTo([int]$cmd, [int]$times) { for ($k = 0; $k -lt $times; $k++) { [void][Laba.Probe]::PostMessage($h, 0x0115, [IntPtr]$cmd, [IntPtr]::Zero); Start-Sleep -Milliseconds 120 } }
$si2 = New-Object Laba.Probe+SCROLLINFO; $si2.cbSize = $si.cbSize; $si2.fMask = 0x3
$null = [Laba.Probe]::GetScrollInfo($h, 1, [ref]$si2); "pos before page-downs: $($si2.nPos) (max=$($si.nMax))"
ScrollTo 2 8   # SB_PAGEDOWN x8
$null = [Laba.Probe]::GetScrollInfo($h, 1, [ref]$si2); "pos after 8x SB_PAGEDOWN: $($si2.nPos)"
ScrollTo 3 1   # SB_PAGEUP -> code does nyPos -= 26 (wrong range)
$null = [Laba.Probe]::GetScrollInfo($h, 1, [ref]$si2); "pos after 1x SB_PAGEUP: $($si2.nPos)"
ScrollTo 1 1   # SB_LINEUP
$null = [Laba.Probe]::GetScrollInfo($h, 1, [ref]$si2); "pos after 1x SB_LINEUP: $($si2.nPos)"
ScrollTo 7 1   # SB_BOTTOM
$null = [Laba.Probe]::GetScrollInfo($h, 1, [ref]$si2); "pos after SB_BOTTOM: $($si2.nPos)"

[void][Laba.Probe]::PostMessage($h, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
Start-Sleep -Milliseconds 700
$p.Refresh()
"closed_cleanly=$($p.HasExited) exitcode=$(if ($p.HasExited) { $p.ExitCode } else { 'n/a' })"
if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force }
