# =====================================================================
# 03 安装 Redis（Windows 移植版 5.0.14）
# 装到 C:\toymall\redis，服务名 ToyMall-Redis，只监听 127.0.0.1:6379
# 说明：Redis 在本项目里只做缓存（购物车/商品），代码里所有 Redis 调用
#       都有 try/catch 兜底，即使 Redis 挂了业务也能跑，只是缓存失效。
# 用法：  .\03-install-redis.ps1
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [string]$ServiceName = 'ToyMall-Redis',
    [int]$MaxMemoryMb = 96
)

. "$PSScriptRoot\lib\common.ps1"

Assert-Admin
Initialize-DeployLog -AppHome $AppHome
New-DirIfMissing $AppHome

Write-Step "安装 Redis"

$redisHome = Join-Path $AppHome 'redis'
$redisExe  = Join-Path $redisHome 'redis-server.exe'
$confFile  = Join-Path $redisHome 'redis.conf'

if ((Test-Path $redisExe) -and (Test-ServiceInstalled $ServiceName)) {
    $st = Get-ServiceStatusText $ServiceName
    if ($st -ne 'Running') { Start-Service $ServiceName }
    Write-Ok "Redis 已安装（$st），跳过安装步骤"
    exit 0
}

# ---- 1. 下载 ----
$zip = Join-Path $AppHome 'payload\redis-windows.zip'
$payloadLocal = Join-Path $PSScriptRoot 'payload\redis-windows.zip'

if (Test-Path $payloadLocal) {
    Write-Ok "使用随包离线文件：$payloadLocal"
    $zip = $payloadLocal
} else {
    $urls = @(
        'https://github.com/tporadowski/redis/releases/download/v5.0.14.1/Redis-x64-5.0.14.1.zip',
        'https://ghproxy.net/https://github.com/tporadowski/redis/releases/download/v5.0.14.1/Redis-x64-5.0.14.1.zip'
    )
    Get-RemoteFile -Urls $urls -Destination $zip -MinBytes 5000000 | Out-Null
}

# ---- 2. 解压 ----
New-DirIfMissing $redisHome
Expand-PackageZip -ZipPath $zip -Destination $redisHome
if (-not (Test-Path $redisExe)) { throw "解压后找不到 redis-server.exe" }
Write-Ok "Redis 程序文件就位：$redisHome"

# ---- 3. 生成配置 ----
$conf = @"
# ToyMall Redis 配置（自动生成）
port 6379
bind 127.0.0.1
protected-mode yes
timeout 0
tcp-keepalive 300

# 2G 小机器：限制内存，超了按 LRU 淘汰
maxmemory ${MaxMemoryMb}mb
maxmemory-policy allkeys-lru

# 纯缓存用途，不需要持久化（省磁盘也省内存）
save ""
appendonly no

loglevel notice
logfile ""
databases 16
"@
[System.IO.File]::WriteAllText($confFile, $conf, (New-Object System.Text.UTF8Encoding($false)))
Write-Ok "已写入配置：$confFile（maxmemory ${MaxMemoryMb}mb）"

# ---- 4. 注册服务 ----
if (-not (Test-ServiceInstalled $ServiceName)) {
    & $redisExe --service-install $confFile --service-name $ServiceName 2>&1 | ForEach-Object { Write-Log $_ 'REDIS' }
    if (-not (Test-ServiceInstalled $ServiceName)) { throw "Redis 服务注册失败" }
    Write-Ok "已注册服务 $ServiceName"
}

Set-Service -Name $ServiceName -StartupType Automatic
if ((Get-Service $ServiceName).Status -ne 'Running') {
    Start-Service $ServiceName
}

if (-not (Wait-TcpPort -Port 6379 -TimeoutSec 30 -Name 'Redis')) {
    throw "Redis 没有在 6379 上监听"
}

# ---- 5. 健康检查：真实发一个 PING ----
$pingOk = $false
try {
    $client = New-Object System.Net.Sockets.TcpClient('127.0.0.1', 6379)
    $stream = $client.GetStream()
    $bytes = [Text.Encoding]::ASCII.GetBytes("PING`r`n")
    $stream.Write($bytes, 0, $bytes.Length)
    $stream.Flush()
    Start-Sleep -Milliseconds 300
    $buf = New-Object byte[] 128
    $n = $stream.Read($buf, 0, 128)
    $resp = [Text.Encoding]::ASCII.GetString($buf, 0, $n)
    $client.Close()
    if ($resp -match 'PONG') { $pingOk = $true; Write-Ok "Redis PING -> PONG" }
    else { Write-Warn2 "Redis 响应异常：$resp" }
} catch {
    Write-Warn2 "Redis PING 失败：$($_.Exception.Message)"
}

Write-Host ""
Write-Host "下一步：  .\04-install-nginx.ps1" -ForegroundColor Cyan
