$out = 'D:\All_studies_files\POVS\TheSeventh\acl-recovery\notepad-test.txt'
try {
    $p = Start-Process -FilePath 'C:\Windows\System32\notepad.exe' -PassThru
    Start-Sleep -Seconds 2
    $p.Refresh()
    "notepad started pid=$($p.Id) exited=$($p.HasExited)" | Set-Content $out
} catch {
    "FAILED: $($_.Exception.Message)" | Set-Content $out
}
