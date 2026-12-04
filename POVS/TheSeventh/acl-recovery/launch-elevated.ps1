Add-Type -AssemblyName System.Windows.Forms
$argLine = '-NoProfile -ExecutionPolicy Bypass -File "D:\All_studies_files\POVS\TheSeventh\acl-recovery\test-runner.ps1"'
$psi = New-Object System.Diagnostics.ProcessStartInfo
$psi.FileName = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery\run-tests.cmd'
$psi.Arguments = ''
$psi.UseShellExecute = $true
$psi.Verb = 'runas'
$psi.WindowStyle = 'Hidden'
try {
    $p = [System.Diagnostics.Process]::Start($psi)
    $p.WaitForExit(180000) | Out-Null
    "child exited: $($p.ExitCode)"
} catch {
    "ELEVATION_FAILED: $($_.Exception.Message)"
}
