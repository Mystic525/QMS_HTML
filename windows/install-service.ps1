# QMS 를 Windows 부팅 시 자동 실행되는 예약 작업(SYSTEM 계정)으로 등록한다. 관리자 권한 PowerShell 필요.
# 사용: install-service.ps1            (등록 + 즉시 시작)
#       install-service.ps1 -Remove    (등록 해제)
param([switch]$Remove)
. "$PSScriptRoot\common.ps1"
$name = 'QMS-Server'

if ($Remove) {
    Stop-ScheduledTask -TaskName $name -ErrorAction SilentlyContinue
    Unregister-ScheduledTask -TaskName $name -Confirm:$false -ErrorAction SilentlyContinue
    Write-Host "$name 등록을 해제했습니다."
    return
}

$ps = "$env:SystemRoot\System32\WindowsPowerShell\v1.0\powershell.exe"
$action    = New-ScheduledTaskAction -Execute $ps -Argument "-NoProfile -ExecutionPolicy Bypass -File `"$PSScriptRoot\start.ps1`""
$trigger   = New-ScheduledTaskTrigger -AtStartup
$principal = New-ScheduledTaskPrincipal -UserId 'SYSTEM' -LogonType ServiceAccount -RunLevel Highest
$settings  = New-ScheduledTaskSettingsSet -StartWhenAvailable -RestartCount 3 -RestartInterval (New-TimeSpan -Minutes 1) -ExecutionTimeLimit ([TimeSpan]::Zero)
Register-ScheduledTask -TaskName $name -Action $action -Trigger $trigger -Principal $principal -Settings $settings -Force | Out-Null
Start-ScheduledTask -TaskName $name
Write-Host "$name 등록 및 시작 완료. 중지: Stop-ScheduledTask -TaskName $name"
