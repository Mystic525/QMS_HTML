# 공통 함수 (다른 스크립트에서 dot-source)
$ErrorActionPreference = 'Stop'
$script:Root    = Split-Path -Parent $PSScriptRoot
$script:EnvFile = Join-Path $PSScriptRoot 'qms.env'

function Read-QmsEnv {
    $map = @{}
    if (-not (Test-Path $script:EnvFile)) { throw "windows\qms.env 가 없습니다. 먼저 install.ps1 을 실행하세요." }
    foreach ($line in Get-Content -Path $script:EnvFile -Encoding UTF8) {
        $t = $line.Trim()
        if ($t -eq '' -or $t.StartsWith('#')) { continue }
        $i = $t.IndexOf('=')
        if ($i -lt 1) { continue }
        $map[$t.Substring(0, $i).Trim()] = $t.Substring($i + 1).Trim()
    }
    return $map
}

function Get-DataDir($cfg) {
    if ($cfg['QMS_DATA_DIR']) { return $cfg['QMS_DATA_DIR'] }
    return (Join-Path $script:Root 'data')
}

function Get-JarPath {
    $dir = Join-Path $script:Root 'backend\build\libs'
    $jar = Get-ChildItem -Path $dir -Filter '*.jar' -ErrorAction SilentlyContinue |
           Where-Object { $_.Name -notlike '*-plain.jar' } | Select-Object -First 1
    if (-not $jar) { throw "빌드된 jar 가 없습니다. install.ps1 을 먼저 실행하세요." }
    return $jar.FullName
}

function New-Secret([int]$bytes = 24) {
    $b = New-Object byte[] $bytes
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
    return ([Convert]::ToBase64String($b) -replace '[^A-Za-z0-9]', 'x')
}
