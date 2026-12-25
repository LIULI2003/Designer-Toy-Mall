# =====================================================================
# 05 初始化数据库
#   1) 导入 schema.sql（14 张表 + 种子数据）
#   2) 创建专用业务账号 toymall（不让应用用 root 连库）
#   3) 生成生产配置 application-prod.yml（写入随机密码 / JWT 密钥）
#
# 注意：schema.sql 开头是 DROP DATABASE IF EXISTS toymall，
#       如果服务器上已经有同名库且有数据，脚本默认会停下来。
#       确认要重建时加 -Force。
# 用法：  .\05-init-database.ps1 [-Force]
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [string]$DbName = 'toymall',
    [string]$AppDbUser = 'toymall',
    [string]$AppDbPassword = '',
    [switch]$Force
)

. "$PSScriptRoot\lib\common.ps1"

Assert-Admin
Initialize-DeployLog -AppHome $AppHome
New-DirIfMissing $AppHome

Write-Step "初始化数据库 $DbName"

$mysqlHome = Join-Path $AppHome 'mysql'
$mysqlCli  = Join-Path $mysqlHome 'bin\mysql.exe'
if (-not (Test-Path $mysqlCli)) { throw "找不到 mysql.exe，请先运行 02-install-mysql.ps1" }

$state = Get-InstallState -AppHome $AppHome
if (-not $state -or -not $state.MySqlRootPassword) {
    throw "缺少 MySQL root 密码（install-state.json），请先运行 02-install-mysql.ps1 或用 -RootPassword 重跑 02"
}
$rootPwd = $state.MySqlRootPassword

# ---- 用 defaults-extra-file 传密码，避免命令行泄露 ----
$confDir = Join-Path $AppHome 'conf'
New-DirIfMissing $confDir
$clientCnf = Join-Path $confDir 'mysql-client.cnf'
$cnf = @"
[client]
host=127.0.0.1
port=3306
user=root
password=$rootPwd
default-character-set=utf8mb4
"@
Set-Content -Path $clientCnf -Value $cnf -Encoding ASCII

function Invoke-Mysql {
    param([string]$Sql, [switch]$Quiet)
    $out = & $mysqlCli "--defaults-extra-file=$clientCnf" "--execute=$Sql" 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "MySQL 执行失败：$out`nSQL: $Sql"
    }
    if (-not $Quiet) { return ($out | Out-String).Trim() }
    return $null
}

# ---- 1. 安全检查：库里有没有数据 ----
$exists = Invoke-Mysql -Sql "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='$DbName';" -Quiet
$dbExists = $false
try {
    $cnt = & $mysqlCli "--defaults-extra-file=$clientCnf" "--skip-column-names" "--execute=SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='$DbName';" 2>$null
    if ("$cnt".Trim() -eq '1') { $dbExists = $true }
} catch { }

if ($dbExists) {
    $tableCnt = & $mysqlCli "--defaults-extra-file=$clientCnf" "--skip-column-names" "--execute=SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$DbName';" 2>$null
    $tableCnt = "$tableCnt".Trim()
    Write-Warn2 "数据库 $DbName 已存在（$tableCnt 张表）"
    if (-not $Force) {
        Write-Host ""
        Write-Host "  schema.sql 会执行 DROP DATABASE $DbName，把现有数据全部清掉。" -ForegroundColor Yellow
        Write-Host "  确认要重建，请加参数重跑：  .\05-init-database.ps1 -Force" -ForegroundColor Yellow
        Write-Host "  只想保留现有数据，就别跑这个脚本，直接做 06。" -ForegroundColor Yellow
        exit 2
    }
    Write-Warn2 "已指定 -Force，将重建数据库"
}

# ---- 2. 定位 schema.sql ----
$schemaCandidates = @(
    (Join-Path $PSScriptRoot 'payload\schema.sql'),
    (Join-Path $PSScriptRoot '..\backend\src\main\resources\schema.sql')
)
$schemaPath = $null
foreach ($c in $schemaCandidates) {
    if (Test-Path $c) { $schemaPath = (Resolve-Path $c).Path; break }
}
if (-not $schemaPath) { throw "找不到 schema.sql，请确认部署包里有 payload\schema.sql" }

$sqlDir = Join-Path $AppHome 'sql'
New-DirIfMissing $sqlDir
Copy-Item $schemaPath (Join-Path $sqlDir 'schema.sql') -Force
$schemaForSource = (Join-Path $sqlDir 'schema.sql').Replace('\', '/')
Write-Ok "schema.sql 已就位：$(Join-Path $sqlDir 'schema.sql')"

# ---- 3. 导入 ----
Write-Log "导入 schema.sql（utf8mb4，约 57 KB）"
$import = & $mysqlCli "--defaults-extra-file=$clientCnf" "--execute=source $schemaForSource" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host ($import | Out-String)
    throw "导入 schema.sql 失败"
}
Write-Ok "schema.sql 导入完成"

# ---- 4. 校验表 ----
$tables = & $mysqlCli "--defaults-extra-file=$clientCnf" "--skip-column-names" "--execute=SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$DbName';" 2>$null
$tableCount = "$tables".Trim()
Write-Ok "数据库 $DbName 已建表 $tableCount 张"
if ([int]$tableCount -lt 14) { Write-Warn2 "预期 14 张表，实际 $tableCount 张，请人工确认" }

$prodCnt = & $mysqlCli "--defaults-extra-file=$clientCnf" "--skip-column-names" "--execute=SELECT COUNT(*) FROM $DbName.products;" 2>$null
Write-Ok "商品种子数据：$("$prodCnt".Trim()) 条"

$adminCnt = & $mysqlCli "--defaults-extra-file=$clientCnf" "--skip-column-names" "--execute=SELECT COUNT(*) FROM $DbName.admin_users;" 2>$null
Write-Ok "后台管理员账号：$("$adminCnt".Trim()) 个"

# ---- 5. 业务账号 ----
if ($AppDbPassword -eq '') {
    if ($state.PSObject.Properties.Name -contains 'DbPassword' -and $state.DbPassword) { $AppDbPassword = $state.DbPassword }
    else { $AppDbPassword = New-RandomPassword -Length 24 }
}

$userSql = @"
CREATE USER IF NOT EXISTS '$AppDbUser'@'localhost' IDENTIFIED BY '$AppDbPassword';
CREATE USER IF NOT EXISTS '$AppDbUser'@'127.0.0.1' IDENTIFIED BY '$AppDbPassword';
ALTER USER '$AppDbUser'@'localhost' IDENTIFIED BY '$AppDbPassword';
ALTER USER '$AppDbUser'@'127.0.0.1' IDENTIFIED BY '$AppDbPassword';
GRANT ALL PRIVILEGES ON $DbName.* TO '$AppDbUser'@'localhost';
GRANT ALL PRIVILEGES ON $DbName.* TO '$AppDbUser'@'127.0.0.1';
FLUSH PRIVILEGES;
"@
Invoke-Mysql -Sql $userSql -Quiet
Write-Ok "已创建业务账号 $AppDbUser（仅授权 $DbName.*）"

# 验证业务账号能连
$appTest = "SELECT COUNT(*) FROM products;" | & $mysqlCli "--host=127.0.0.1" "--user=$AppDbUser" "--password=$AppDbPassword" "--database=$DbName" "--skip-column-names" 2>&1
if ($LASTEXITCODE -ne 0) { throw "业务账号连接测试失败：$appTest" }
Write-Ok "业务账号连接测试通过（products: $("$appTest".Trim()) 行）"

# ---- 6. 生成生产配置 ----
$tpl = Join-Path $PSScriptRoot 'conf\application-prod.yml'
if (-not (Test-Path $tpl)) { throw "缺少配置模板：$tpl" }

$jwtSecret = $null
if ($state.PSObject.Properties.Name -contains 'JwtSecret' -and $state.JwtSecret) { $jwtSecret = $state.JwtSecret }
else { $jwtSecret = New-RandomHex -Bytes 48 }

$yml = Get-Content $tpl -Raw -Encoding UTF8
$yml = $yml.Replace('__DB_PASSWORD__', $AppDbPassword).Replace('__JWT_SECRET__', $jwtSecret)
$prodYml = Join-Path $confDir 'application-prod.yml'
# 必须写成 UTF-8 无 BOM：带 BOM 会让 Spring Boot 解析 YAML 首行 schema 失败
[System.IO.File]::WriteAllText($prodYml, $yml, (New-Object System.Text.UTF8Encoding($false)))
Write-Ok "已生成生产配置：$prodYml"

# ---- 7. 保存状态 ----
$state | Add-Member -NotePropertyName DbPassword -NotePropertyValue $AppDbPassword -Force
$state | Add-Member -NotePropertyName JwtSecret  -NotePropertyValue $jwtSecret      -Force
$state | Add-Member -NotePropertyName DbUser     -NotePropertyValue $AppDbUser      -Force
$state | Add-Member -NotePropertyName DbName     -NotePropertyValue $DbName         -Force
Save-InstallState -State $state -AppHome $AppHome

Write-Host ""
Write-Host "数据库账号信息（请自行保存）：" -ForegroundColor Cyan
Write-Host ("  业务账号 : {0}" -f $AppDbUser)
Write-Host ("  业务密码 : {0}" -f $AppDbPassword)
Write-Host ("  root 密码: {0}" -f $rootPwd)
Write-Host ""
Write-Host "下一步：  .\06-deploy-app.ps1" -ForegroundColor Cyan
