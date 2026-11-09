# QMS 서버 실행 (포그라운드). windows\qms.env 를 환경변수로 주입하고 Spring `windows` 프로파일로 기동한다.
. "$PSScriptRoot\common.ps1"

$cfg  = Read-QmsEnv
$data = Get-DataDir $cfg
New-Item -ItemType Directory -Force -Path (Join-Path $data 'db'), (Join-Path $data 'logs') | Out-Null

foreach ($k in $cfg.Keys) {
    if ($k -eq 'QMS_DATA_DIR') { continue }
    if ($cfg[$k] -ne '') { Set-Item -Path "Env:$k" -Value $cfg[$k] }
}
# H2 URL 에서 역슬래시 문제를 피하기 위해 슬래시로 변환
$env:QMS_DATA_DIR     = $data -replace '\\', '/'
$env:QMS_FRONTEND_DIR = (Join-Path $script:Root 'frontend') -replace '\\', '/'
$env:SPRING_PROFILES_ACTIVE = 'windows'

$jar = Get-JarPath
Write-Host "QMS 시작: http://localhost:$($cfg['SERVER_PORT'])/   (종료: Ctrl+C)"
Set-Location $script:Root
& java -jar $jar
exit $LASTEXITCODE
