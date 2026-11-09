# QMS Windows 최초 설치: Java 확인 -> qms.env 생성(비밀값 자동 생성) -> 백엔드 빌드 -> 데이터 폴더 생성
# 사용: PowerShell 에서  powershell -ExecutionPolicy Bypass -File windows\install.ps1
. "$PSScriptRoot\common.ps1"

# 1) Java 21 확인
try { $v = (& java -version 2>&1 | Select-Object -First 1).ToString() } catch { $v = '' }
if ($v -notmatch '"(\d+)') { throw "Java 가 설치되어 있지 않습니다. JDK 21 (예: Eclipse Temurin 21) 을 설치하고 PATH 에 추가하세요." }
if ([int]$Matches[1] -lt 21) { throw "Java 21 이상이 필요합니다. 현재: $v" }
Write-Host "Java 확인: $v"

# 2) 설정 파일 생성 (이미 있으면 유지)
if (-not (Test-Path $script:EnvFile)) {
    $text = Get-Content -Path (Join-Path $PSScriptRoot 'qms.env.example') -Raw -Encoding UTF8
    $text = [regex]::Replace($text, '__GENERATED__', { New-Secret 24 })
    # JWT_SECRET 은 32바이트 이상이어야 하므로 더 길게 다시 생성
    $text = [regex]::Replace($text, '(?m)^JWT_SECRET=.*$', "JWT_SECRET=$(New-Secret 48)")
    [System.IO.File]::WriteAllText($script:EnvFile, $text, (New-Object System.Text.UTF8Encoding($false)))
    Write-Host "windows\qms.env 를 생성했습니다 (관리자 비밀번호는 ADMIN_PASSWORD 항목 참고)."
} else {
    Write-Host "기존 windows\qms.env 를 유지합니다."
}

# 3) 데이터 폴더
$cfg = Read-QmsEnv
$data = Get-DataDir $cfg
New-Item -ItemType Directory -Force -Path (Join-Path $data 'db'), (Join-Path $data 'logs'), (Join-Path $data 'backup') | Out-Null
Write-Host "데이터 폴더: $data"

# 4) 빌드 (테스트 제외)
Push-Location (Join-Path $script:Root 'backend')
try {
    & .\gradlew.bat --no-daemon clean bootJar -x test
    if ($LASTEXITCODE -ne 0) { throw "빌드 실패 (gradlew exit $LASTEXITCODE)" }
} finally { Pop-Location }

Write-Host ""
Write-Host "설치 완료. 실행: windows\start.bat   /   서비스 등록: windows\install-service.ps1 (관리자 권한)"
Write-Host "접속: http://localhost:$($cfg['SERVER_PORT'])/"
