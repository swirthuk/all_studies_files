$ErrorActionPreference = 'Stop'
$root = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery'
$trace = Join-Path $root 'test-trace.txt'
function T([string]$m) { Add-Content -Path $trace -Value "$(Get-Date -Format HH:mm:ss.fff) $m" -Encoding UTF8 }
Set-Content -Path $trace -Value "start" -Encoding UTF8

Add-Type -Namespace Laba -Name T -MemberDefinition @'
[StructLayout(LayoutKind.Sequential)] public struct SCROLLINFO { public uint cbSize; public uint fMask; public int nMin; public int nMax; public uint nPage; public int nPos; public int nTrackPos; }
[DllImport("user32.dll")] public static extern bool GetScrollInfo(IntPtr h, int bar, ref SCROLLINFO si);
[DllImport("user32.dll")] public static extern IntPtr GetDlgItem(IntPtr dlg, int id);
[DllImport("user32.dll", EntryPoint="SendMessageW")] public static extern IntPtr Send(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint msg, IntPtr w, IntPtr l);
[DllImport("user32.dll", EntryPoint="GetWindowTextW", CharSet=CharSet.Unicode)] public static extern int GetText(IntPtr h, System.Text.StringBuilder sb, int n);
[DllImport("user32.dll")] public static extern IntPtr GetParent(IntPtr h);
[DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern IntPtr FindWindowEx(IntPtr parent, IntPtr after, string cls, string title);
[DllImport("user32.dll")] public static extern int GetDlgCtrlID(IntPtr h);
[DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
[StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
'@

function RunApp([string]$exe) {
    $out = New-Object System.Collections.Generic.List[string]
    $p = Start-Process -FilePath $exe -PassThru
    $h = [IntPtr]::Zero
    for ($i = 0; $i -lt 100; $i++) {
        Start-Sleep -Milliseconds 150; $p.Refresh()
        if ($p.HasExited) { $out.Add("EXITED during startup code=$($p.ExitCode)"); return $out }
        if ($p.MainWindowHandle -ne [IntPtr]::Zero) { $h = $p.MainWindowHandle; break }
    }
    if ($h -eq [IntPtr]::Zero) { $out.Add('no main window'); return $out }

    $sb = New-Object System.Text.StringBuilder 256
    [void][Laba.T]::GetText($h, $sb, 256)
    $out.Add("window title: $($sb.ToString())")

    # enumerate every child window and classify buttons / radios by text
    $buttons = @{}; $radios = @{}
    $child = [IntPtr]::Zero
    $rows = 0
    do {
        $child = [Laba.T]::FindWindowEx($h, $child)
        if ($child -eq [IntPtr]::Zero) { break }
        $rows++
        $sb.Clear() | Out-Null; [void][Laba.T]::GetText($child, $sb, 256)
        $txt = $sb.ToString()
        if ($txt.StartsWith('Кнопка')) { $buttons[$txt] = $child }
        elseif ($txt.StartsWith('Радио')) { $radios[$txt] = $child }
    } while ($true)
    $out.Add("children=$rows buttons=$($buttons.Count) radios=$($radios.Count)")

    function PressedButton() {
        $names = @()
        foreach ($k in $buttons.Keys) { if (([Laba.T]::Send($buttons[$k], 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -ne 0) { $names += $k } }
        return ($names | Sort-Object) -join '; '
    }
    function CheckedRadio() {
        $names = @()
        foreach ($k in $radios.Keys) { if (([Laba.T]::Send($radios[$k], 0x00F1, [IntPtr]::Zero, [IntPtr]::Zero)).ToInt64() -eq 1) { $names += $k } }
        return ($names | Sort-Object) -join '; '
    }
    function Report([string]$when) {
        $out.Add("${when}: pressed-button=[$(PressedButton)] checked-radio=[$(CheckedRadio)]")
    }
    Report 'initial'

    function ClickButton($n) { $c = $buttons["Кнопка $n"]; [void][Laba.T]::Send($h, 0x0111, [IntPtr][Laba.T]::GetDlgCtrlID($c), [IntPtr]$c); Start-Sleep -Milliseconds 120 }
    function ClickRadio($n)  { $c = $radios["Радио $n"];  [void][Laba.T]::Send($h, 0x0111, [IntPtr][Laba.T]::GetDlgCtrlID($c), [IntPtr]$c); Start-Sleep -Milliseconds 120 }

    # programmatic WM_COMMAND clicks on the radio as a client would send them
    $c = $radios['Радио 7']; [void][Laba.T]::Send($h, 0x0111, [IntPtr][Laba.T]::GetDlgCtrlID($c), [IntPtr]$c); Start-Sleep -Milliseconds 150
    Report 'after WM_COMMAND click on Радио 7'

    ClickButton 3;   Report 'after click on Кнопка 3'
    ClickRadio 5;    Report 'after click on Радио 5'
    ClickButton 1300; Report 'after click on Кнопка 1300'
    ClickButton 1;   Report 'after click on Кнопка 1'
    ClickRadio 1;    Report 'after click on Радио 1'

    # layout: rows must be ordered, radios to the right of buttons, no overlap
    $b1 = New-Object Laba.T+RECT; $b2 = New-Object Laba.T+RECT; $r1 = New-Object Laba.T+RECT
    [void][Laba.T]::GetWindowRect($buttons['Кнопка 1'], [ref]$b1)
    [void][Laba.T]::GetWindowRect($buttons['Кнопка 2'], [ref]$b2)
    [void][Laba.T]::GetWindowRect($radios['Радио 1'], [ref]$r1)
    $out.Add("layout: button1 h=$($b1.B - $b1.T)px top=$($b1.T), button2 top=$($b2.T) (step=$($b2.T - $b1.T)), radio1 left-button1 left=$($r1.L - $b1.L)")

    # scrolling through the mouse wheel, which is how a user scrolls
    $si = New-Object Laba.T+SCROLLINFO; $si.cbSize = 28; $si.fMask = 0x17
    [void][Laba.T]::GetScrollInfo($h, 1, [ref]$si)
    $out.Add("scroll initial: min=$($si.nMin) max=$($si.nMax) page=$($si.nPage) pos=$($si.nPos)")
    $clock = [Diagnostics.Stopwatch]::StartNew()
    while ($clock.ElapsedMilliseconds -lt 900) { [void][Laba.T]::PostMessage($h, 0x020A, [IntPtr]([long](-120 -shl 16)), [IntPtr]::Zero); Start-Sleep -Milliseconds 30 }
    [void][Laba.T]::GetScrollInfo($h, 1, [ref]$si)
    $out.Add("scroll after mouse-wheel-down for ~1s: pos=$($si.nPos)")

    [void][Laba.T]::PostMessage($h, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
    Start-Sleep -Milliseconds 800
    $p.Refresh()
    $out.Add("closed: exited=$($p.HasExited) code=$(if ($p.HasExited) { $p.ExitCode } else { 'n/a' })")
    if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force }
    return $out
}

$orig = RunApp 'C:\Users\user\AppData\Local\Temp\dsh-sDzCaE\original.exe'
$new  = RunApp (Join-Path $root 'build\Laba7.exe')

$lines = @('===== ORIGINAL =====') + $orig + @('', '===== IMPROVED =====') + $new
$lines | Set-Content -Path (Join-Path $root 'test-results.txt') -Encoding UTF8
T 'done'
