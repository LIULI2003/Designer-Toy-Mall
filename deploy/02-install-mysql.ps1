# =====================================================================
# 02 安装 MySQL 8.0（免安装 zip 版 + 低内存调优）
# 装到 C:\toymall\mysql，服务名 ToyMall-MySQL，只监听 127.0.0.1:3306
# 用法：  .\02-install-mysql.ps1
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [string]$ServiceName = 'ToyMall-MySQL',
    [string]$ZipVersion = '8.0.28',
    [string]$RootPassword = ''
)

. "$PSScriptRoot\lib\common.ps1"

Assert-Admin
Initialize-DeployLog -AppHome $AppHome
New-DirIfMissing $AppHome

Write-Step "安装 MySQL $ZipVersion"

$mysqlHome = Join-Path $AppHome 'mysql'
$mysqld    = Join-Path $mysqlHome 'bin\mysqld.exe'
$mysqlCli  = Join-Path $mysqlHome 'bin\mysql.exe'
$myIni     = Join-Path $mysqlHome 'my.ini'
$dataDir   = Join-Path $mysqlHome 'data'

# 已经装好就直接退出
if ((Test-Path $mysqld) -and (Test-ServiceInstalled $ServiceName)) {
    $st = Get-ServiceStatusText $ServiceName
    if ($st -ne 'Running') { Start-Service $ServiceName; Write-Ok "已启动已有服务 $ServiceName" }
    Write-Ok "MySQL 已安装（$st），跳过安装步骤"
    exit 0
}

# ---- 1. VC++ 运行库（MySQL 8 依赖 vcruntime140_1.dll） ----
Write-Log "检查 Visual C++ 运行库"
if (-not (Test-Path 'C:\Windows\System32\vcruntime140_1.dll')) {
    Write-Warn2 "缺少 vcruntime140_1.dll，安装 VC++ 2015-2022 运行库"
    $vc = Join-Path $AppHome 'payload\vc_redist.x64.exe'
    $vcLocal = Join-Path $PSScriptRoot 'payload\vc_redist.x64.exe'
    if (Test-Path $vcLocal) { $vc = $vcLocal }
    else { Get-RemoteFile -Urls @('https://aka.ms/vs/17/release/vc_redist.x64.exe') -Destination $vc -MinBytes 10000000 | Out-Null }
    Start-Process -FilePath $vc -ArgumentList '/install', '/quiet', '/norestart' -Wait
    if (-not (Test-Path 'C:\Windows\System32\vcruntime140_1.dll')) {
        Write-Warn2 "VC++ 运行库安装后仍未找到 vcruntime140_1.dll，若 MySQL 启动失败请手动安装"
    } else {
        Write-Ok "VC++ 运行库安装完成"
    }
} else {
    Write-Ok "VC++ 运行库已存在"
}

# ---- 2. 下载 MySQL zip ----
$zip = Join-Path $AppHome 'payload\mysql-winx64.zip'
$payloadLocal = Join-Path $PSScriptRoot 'payload\mysql-winx64.zip'

if (Test-Path $payloadLocal) {
    Write-Ok "使用随包离线文件：$payloadLocal"
    $zip = $payloadLocal
} else {
    $urls = @(
        "https://mirrors.aliyun.com/mysql/MySQL-8.0/mysql-$ZipVersion-winx64.zip",
        "https://mirrors.huaweicloud.com/mysql/Downloads/MySQL-8.0/mysql-$ZipVersion-winx64.zip",
        "https://mirrors.tuna.tsinghua.edu.cn/mysql/downloads/MySQL-8.0/mysql-$ZipVersion-winx64.zip"
    )
    Get-RemoteFile -Urls $urls -Destination $zip -MinBytes 150000000 | Out-Null
}

# ---- 3. 解压 ----
$tmp = Join-Path $AppHome 'payload\_mysql_tmp'
if (Test-Path $tmp) { Remove-Item $tmp -Recurse -Force }
New-DirIfMissing $tmp
Expand-PackageZip -ZipPath $zip -Destination $tmp

$inner = Get-ChildItem $tmp -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'bin\mysqld.exe') } | Select-Object -First 1
if (-not $inner) { throw "解压后找不到 bin\mysqld.exe，安装包结构异常" }

if (Test-Path $mysqlHome) {
    Write-Warn2 "目标目录已存在，清理旧的程序文件（保留 data 目录）"
    Get-ChildItem $mysqlHome -Exclude 'data' | Remove-Item -Recurse -Force -ErrorAction SilentlyContinue
}
New-DirIfMissing $mysqlHome
Copy-Item -Path (Join-Path $inner.FullName '*') -Destination $mysqlHome -Recurse -Force
Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
Write-Ok "MySQL 程序文件就位：$mysqlHome"

# ---- 4. 写 my.ini ----
$iniTemplate = Join-Path $PSScriptRoot 'conf\my.ini'
if (-not (Test-Path $iniTemplate)) { throw "缺少配置文件：$iniTemplate" }
Copy-Item $iniTemplate $myIni -Force
Write-Ok "已写入配置：$myIni（2G 内存调优版）"

# ---- 5. 初始化数据目录 ----
if (Test-Path (Join-Path $dataDir 'mysql')) {
    Write-Warn2 "data 目录已初始化，跳过 --initialize"
} else {
    New-DirIfMissing $dataDir
    Write-Log "初始化数据目录（--initialize-insecure，root 初始无密码）"
    & $mysqld "--defaults-file=$myIni" --initialize-insecure --console 2>&1 | ForEach-Object { Write-Log $_ 'MYSQL' }
    if ($LASTEXITCODE -ne 0) { throw "MySQL 初始化失败，退出码 $LASTEXITCODE。查看 $dataDir\error.log" }
    Write-Ok "数据目录初始化完成"
}

# ---- 6. 注册并启动服务 ----
if (-not (Test-ServiceInstalled $ServiceName)) {
    & $mysqld --install $ServiceName "--defaults-file=$myIni" 2>&1 | ForEach-Object { Write-Log $_ 'MYSQL' }
    if ($LASTEXITCODE -ne 0) { throw "MySQL 服务注册失败" }
    Write-Ok "已注册服务 $ServiceName"
    # 服务失败时自动重启
    & sc.exe failure $ServiceName reset= 86400 actions= restart/5000/restart/10000/none/0 | Out-Null
}

Set-Service -Name $ServiceName -StartupType Automatic
if ((Get-Service $ServiceName).Status -ne 'Running') {
    Write-Log "启动 MySQL 服务"
    Start-Service $ServiceName
}
if (-not (Wait-TcpPort -Port 3306 -TimeoutSec 120 -Name 'MySQL')) {
    throw "MySQL 没有在 3306 上监听。请查看 $(Join-Path $dataDir 'error.log')"
}

# ---- 7. 设置 root 密码 ----
$state = Get-InstallState -AppHome $AppHome
if ($RootPassword -eq '') {
    if ($state -and $state.MySqlRootPassword) { $RootPassword = $state.MySqlRootPassword }
    else { $RootPassword = New-RandomPassword -Length 20 }
}

# 先试空密码，能连说明还是初始状态
$emptyOk = $false
try {
    & $mysqlCli "--user=root" "--host=127.0.0.1" "--port=3306" "--skip-password" "-e" "SELECT 1;" 2>$null | Out-Null
    if ($LASTEXITCODE -eq 0) { $emptyOk = $true }
} catch { }

if ($emptyOk) {
    $sql = "ALTER USER 'root'@'localhost' IDENTIFIED BY '$RootPassword'; FLUSH PRIVILEGES;"
    $sql | & $mysqlCli "--user=root" "--host=127.0.0.1" "--port=3306" "--skip-password" 2>&1 | ForEach-Object { Write-Log $_ 'MYSQL' }
    if ($LASTEXITCODE -ne 0) { throw "设置 root 密码失败" }
    Write-Ok "已设置 root 密码（保存在 install-state.json）"
} else {
    Write-Warn2 "root 已有密码（不是初始状态），沿用 install-state.json 中的密码"
}

# 验证密码
& $mysqlCli "--user=root" "--password=$RootPassword" "--host=127.0.0.1" "--port=3306" "-e" "SELECT VERSION();" 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    throw "用新密码连不上 MySQL。如果这台机器之前装过 MySQL，请用 -RootPassword 参数传入手工设置的密码重跑。"
}
Write-Ok "root 密码验证通过"

# ---- 8. 保存状态 ----
if (-not $state) { $state = @{} }
$state['MySqlRootPassword'] = $RootPassword
$state['MySqlInstalledAt']  = (Get-Date).ToString('s')
Save-InstallState -State $state -AppHome $AppHome

Write-Host ""
Write-Host "下一步：  .\03-install-redis.ps1" -ForegroundColor Cyan
