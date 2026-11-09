# 데이터 폴더(파일 DB + 로그)를 zip 으로 백업한다. 파일 DB 일관성을 위해 서버를 잠시 멈춘다.
# 사용: backup.ps1 [-Restore <zip 경로>]   (복원 시에도 서버를 멈추고 data 폴더를 교체)
param([string]$Restore)
. "$PSScriptRoot\common.ps1"
$cfg  = Read-QmsEnv
$data = Get-DataDir $cfg
$name = 'QMS-Server'

$task = Get-ScheduledTask -TaskName $name -ErrorAction SilentlyContinue
$wasRunning = $task -and $task.State -eq 'Running'
if ($wasRunning) { Stop-ScheduledTask -TaskName $name; Start-Sleep -Seconds 5 }
else { Write-Host "예약 작업이 아닌 수동 실행 중이면 먼저 start.bat 창을 종료하세요." }

try {
    if ($Restore) {
        if (-not (Test-Path $Restore)) { throw "백업 파일이 없습니다: $Restore" }
        $db = Join-Path $data 'db'
        if (Test-Path $db) { Remove-Item -Recurse -Force $db }
        Expand-Archive -Path $Restore -DestinationPath $data -Force
        Write-Host "복원 완료: $Restore"
    } else {
        $dir = Join-Path $data 'backup'
        New-Item -ItemType Directory -Force -Path $dir | Out-Null
        $zip = Join-Path $dir ("qms-" + (Get-Date -Format 'yyyyMMdd-HHmmss') + ".zip")
        $items = @((Join-Path $data 'db'))
        Compress-Archive -Path $items -DestinationPath $zip
        Write-Host "백업 완료: $zip"
    }
} finally {
    if ($wasRunning) { Start-ScheduledTask -TaskName $name }
}
