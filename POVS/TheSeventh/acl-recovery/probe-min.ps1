$ErrorActionPreference = 'Stop'
$dir = 'C:\Users\user\AppData\Local\Temp\dsh-sDzCaE\laba7_probe'
Add-Type -Namespace Laba -Name Probe -MemberDefinition @'
[DllImport("user32.dll")] public static extern int GetWindowLong(IntPtr h, int i);
[DllImport("user32.dll")] public static extern bool GetScrollInfo(IntPtr h, int bar, ref SCROLLINFO si);
[DllImport("user32.dll")] public static extern IntPtr GetDlgItem(IntPtr dlg, int id);
[DllImport("user32.dll")] public static extern IntPtr SendMessageTimeout(IntPtr h, uint msg, IntPtr w, IntPtr l, uint flags, uint timeout, out IntPtr result);
[StructLayout(LayoutKind.Sequential)]
public struct SCROLLINFO { public uint cbSize; public uint fMask; public int nMin; public int nMax; public uint nPage; public int nPos; public int nTrackPos; }
'@

"step: start"
$p = Start-Process -FilePath "$dir\probe.exe" -PassThru
"step: started pid=$($p.Id)"
for ($i = 0; $i -lt 60; $i++) {
    Start-Sleep -Milliseconds 200
    $p.Refresh()
    if ($p.HasExited) { "step: EXITED code=$($p.ExitCode)"; return }
    if ($p.MainWindowHandle -ne [IntPtr]::Zero) { break }
}
$h = $p.MainWindowHandle
"step: hwnd=$h titled='$($p.MainWindowTitle)'"
"step: wsVScroll=$([bool]([Laba.Probe]::GetWindowLong($h, -16) -band 0x00200000))"

$si = New-Object Laba.Probe+SCROLLINFO
$si.cbSize = 28
$si.fMask = 0x17
"step: scrollinfo calling"
$ok = [Laba.Probe]::GetScrollInfo($h, 1, [ref]$si)
"step: scrollinfo ok=$ok min=$($si.nMin) max=$($si.nMax) page=$($si.nPage) pos=$($si.nPos)"

"step: probe first/last control ids"
foreach ($id in 0, 1, 2598, 2599) { "  id $id -> $([Laba.Probe]::GetDlgItem($h, $id))" }

$r = [IntPtr]::Zero
$okSt = [Laba.Probe]::SendMessageTimeout($h, 0x0111, [IntPtr]1, [IntPtr]::Zero, 1, 3000, [ref]$r)
"step: SendMessageTimeout WM_COMMAND -> ok=$okSt"

"step: close"
[void][Laba.Probe]::SendMessageTimeout($h, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero, 1, 3000, [ref]$r)
Start-Sleep -Milliseconds 1000
$p.Refresh()
"step: exited=$($p.HasExited)"
if (-not $p.HasExited) { Stop-Process -Id $p.Id -Force; "step: forced" }
"step: done"
