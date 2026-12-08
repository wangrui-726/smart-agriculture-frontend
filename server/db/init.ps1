# 一键初始化智慧农业数据库
# 用法：powershell -ExecutionPolicy Bypass -File .\server\db\init.ps1
# 可用环境变量 DB_PASSWORD 传入 root 密码，未设置时会安全提示输入

$ErrorActionPreference = 'Stop'
$mysql = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
if (-not (Test-Path $mysql)) {
    $cmd = Get-Command mysql.exe -ErrorAction SilentlyContinue
    if (-not $cmd) { throw '未找到 mysql.exe，请修改脚本中的路径' }
    $mysql = $cmd.Source
}

$password = $env:DB_PASSWORD
if (-not $password) {
    $secure = Read-Host '请输入 MySQL root 密码' -AsSecureString
    $bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try {
        $password = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    }
}

$env:MYSQL_PWD = $password
$base = Split-Path -Parent $MyInvocation.MyCommand.Path
$work = Join-Path $env:TEMP 'agri_db_init'
if (Test-Path $work) { Remove-Item $work -Recurse -Force }
New-Item -ItemType Directory -Path $work | Out-Null
$files = @('01_core.sql', '03_farm_trace.sql', '04_iot.sql', '05_gis_report.sql', '06_screen_mobile_h5.sql', '99_seed.sql')

try {
    foreach ($file in $files) {
        $source = Join-Path $base $file
        if (-not (Test-Path $source)) { throw "Missing script: $source" }
        $target = Join-Path $work $file
        Copy-Item $source $target -Force
        Write-Host "Running $file ..."
        & $mysql --default-character-set=utf8mb4 -u root -e "source $target"
        if ($LASTEXITCODE -ne 0) { throw "Failed: $file" }
    }
    & $mysql --default-character-set=utf8mb4 -u root -e "SELECT COUNT(*) AS user_count FROM smart_agriculture.sys_user;"
    Write-Host 'Database initialized: smart_agriculture'
} finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
