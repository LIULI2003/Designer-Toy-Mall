# =====================================================================
# 公共函数库 —— 所有部署脚本都 dot-source 这个文件
# 目标环境：Windows Server 2019/2022/2025 + Windows PowerShell 5.1
# =====================================================================

# 说明：不把 $ErrorActionPreference 设成 Stop —— Windows PowerShell 5.1 下
# 那样会让 java/mysql 这类"往 stderr 写正常信息"的程序被当成致命错误中断。
# 改用：原生程序靠 $LASTEXITCODE 判断，cmdlet 一律 -ErrorAction Stop。
$ErrorActionPreference = 'Continue'
$PSDefaultParameterValues['*:ErrorAction'] = 'Stop'
Set-StrictMode -Version 2.0

# TLS 1.2（Server 2019 默认没开，会导致下载 GitHub 失败）
try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 -bor [Net.SecurityProtocolType]::Tls11
} catch { }

$script:LogRoot = $null
$script:LogFile = $null

function Initialize-DeployLog {
    param([string]$AppHome = 'C:\toymall')
    $dir = Join-Path $AppHome 'logs\deploy'
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Path $dir -Force | Out-Null }
    $script:LogRoot = $dir
    $stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
    $script:LogFile = Join-Path $dir ("deploy-$stamp.log")
}

function Write-Log {
    param([string]$Message, [string]$Level = 'INFO')
    $line = "[{0}] [{1}] {2}" -f (Get-Date -Format 'HH:mm:ss'), $Level, $Message
    Write-Host $line
    if ($script:LogRoot) { Add-Content -Path $script:LogFile -Value $line -Encoding UTF8 }
}

function Write-Step { param([string]$Message) Write-Host ""; Write-Log "===== $Message =====" 'STEP' }
function Write-Ok   { param([string]$Message) Write-Host "  [OK]   $Message" -ForegroundColor Green;  Write-Log $Message 'OK' }
function Write-Warn2{ param([string]$Message) Write-Host "  [WARN] $Message" -ForegroundColor Yellow; Write-Log $Message 'WARN' }
function Write-Fail { param([string]$Message) Write-Host "  [FAIL] $Message" -ForegroundColor Red;    Write-Log $Message 'ERROR' }

function Assert-Admin {
    $id = [Security.Principal.WindowsIdentity]::GetCurrent()
    $p  = New-Object Security.Principal.WindowsPrincipal($id)
    if (-not $p.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)) {
        throw "本脚本必须以【管理员身份】运行。请右键 PowerShell -> 以管理员身份运行，再执行本脚本。"
    }
}

function New-DirIfMissing {
    param([string]$Path)
    if (-not (Test-Path $Path)) { New-Item -ItemType Directory -Path $Path -Force | Out-Null }
}

# 取 java -version 的版本号（java 把版本写到 stderr，直接 Out-String 会带上 "java.exe : " 前缀）
function Get-JavaVersionLine {
    param([string]$JavaExe = 'java.exe')
    $lines = @(& $JavaExe -version 2>&1 | ForEach-Object { "$_" })
    $hit = $lines | Where-Object { $_ -match 'version' } | Select-Object -First 1
    if (-not $hit) { $hit = ($lines -join ' ') }
    return ($hit -replace '^.*?\b(java|openjdk)[\w\.]*\s*:\s*', '').Trim()
}

# ---------------------------------------------------------------------
# 下载：按顺序尝试多个镜像，任何一个成功即可
# ---------------------------------------------------------------------
function Get-RemoteFile {
    param(
        [string[]]$Urls,
        [string]$Destination,
        [int64]$MinBytes = 65536,
        [int]$Retries = 2
    )

    if ((Test-Path $Destination) -and ((Get-Item $Destination).Length -ge $MinBytes)) {
        Write-Ok "已存在，跳过下载：$(Split-Path $Destination -Leaf)"
        return $Destination
    }

    New-DirIfMissing (Split-Path $Destination -Parent)
    $tmp = "$Destination.part"

    foreach ($url in $Urls) {
        for ($attempt = 1; $attempt -le $Retries; $attempt++) {
            try {
                Write-Log "下载($attempt/$Retries): $url" 'INFO'
                $sw = [Diagnostics.Stopwatch]::StartNew()

                # 用 WebClient 走事件回调，才能显示进度；IWR 在 5.1 下下大文件慢
                $wc = New-Object System.Net.WebClient
                $wc.Headers.Add('User-Agent', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) ToyMallDeploy/1.0')
                try {
                    $wc.DownloadFile($url, $tmp)
                } finally {
                    $wc.Dispose()
                }

                $sw.Stop()
                $len = (Get-Item $tmp).Length
                if ($len -lt $MinBytes) { throw "文件太小 ($len 字节)，可能是错误页" }

                Move-Item -Path $tmp -Destination $Destination -Force
                Write-Ok ("下载完成 {0:N1} MB，用时 {1:N0}s" -f ($len / 1MB), $sw.Elapsed.TotalSeconds)
                return $Destination
            }
            catch {
                Write-Warn2 ("下载失败：{0}" -f $_.Exception.Message)
                if (Test-Path $tmp) { Remove-Item $tmp -Force -ErrorAction SilentlyContinue }
                Start-Sleep -Seconds 2
            }
        }
    }
    throw "所有下载源都失败了，请检查服务器能否访问外网。目标：$Destination"
}

# ---------------------------------------------------------------------
# 解压（优先用 7z/tar，回退 Expand-Archive）
# ---------------------------------------------------------------------
function Expand-PackageZip {
    param([string]$ZipPath, [string]$Destination)

    New-DirIfMissing $Destination
    $tar = Get-Command tar.exe -ErrorAction SilentlyContinue
    if ($tar) {
        Write-Log "用 tar 解压：$(Split-Path $ZipPath -Leaf)"
        & tar.exe -xf $ZipPath -C $Destination
        if ($LASTEXITCODE -ne 0) { throw "tar 解压失败：$ZipPath" }
    }
    else {
        Write-Log "用 Expand-Archive 解压：$(Split-Path $ZipPath -Leaf)"
        Expand-Archive -Path $ZipPath -DestinationPath $Destination -Force
    }
    Write-Ok "解压完成 -> $Destination"
}

# ---------------------------------------------------------------------
# 端口探测
# ---------------------------------------------------------------------
function Test-TcpPort {
    param([string]$ComputerName = '127.0.0.1', [int]$Port, [int]$TimeoutMs = 1500)
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $iar = $client.BeginConnect($ComputerName, $Port, $null, $null)
        if (-not $iar.AsyncWaitHandle.WaitOne($TimeoutMs)) { return $false }
        $client.EndConnect($iar)
        return $true
    }
    catch { return $false }
    finally { $client.Close() }
}

function Wait-TcpPort {
    param([int]$Port, [int]$TimeoutSec = 90, [string]$Name = 'service')
    $deadline = (Get-Date).AddSeconds($TimeoutSec)
    while ((Get-Date) -lt $deadline) {
        if (Test-TcpPort -Port $Port) { Write-Ok "$Name 已监听端口 $Port"; return $true }
        Start-Sleep -Milliseconds 800
    }
    Write-Warn2 "$Name 在 $TimeoutSec 秒内没有监听端口 $Port"
    return $false
}

# ---------------------------------------------------------------------
# 服务判断
# ---------------------------------------------------------------------
function Test-ServiceInstalled {
    param([string]$Name)
    return [bool](Get-Service -Name $Name -ErrorAction SilentlyContinue)
}

function Get-ServiceStatusText {
    param([string]$Name)
    $s = Get-Service -Name $Name -ErrorAction SilentlyContinue
    if (-not $s) { return '未安装' }
    return $s.Status
}

# ---------------------------------------------------------------------
# 安装状态文件（保存生成的密码等，避免脚本之间传参）
# ---------------------------------------------------------------------
function Get-InstallState {
    param([string]$AppHome = 'C:\toymall')
    $f = Join-Path $AppHome 'install-state.json'
    if (Test-Path $f) {
        return (Get-Content $f -Raw -Encoding UTF8 | ConvertFrom-Json)
    }
    return $null
}

function Save-InstallState {
    param([hashtable]$State, [string]$AppHome = 'C:\toymall')
    New-DirIfMissing $AppHome
    $f = Join-Path $AppHome 'install-state.json'
    [System.IO.File]::WriteAllText($f, ($State | ConvertTo-Json -Depth 5), (New-Object System.Text.UTF8Encoding($false)))
    Write-Ok "安装状态已保存：$f"
}

function New-RandomPassword {
    param([int]$Length = 24)
    $chars = 'abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789@#%+='
    $bytes = New-Object byte[] $Length
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    $sb = New-Object System.Text.StringBuilder
    foreach ($b in $bytes) { [void]$sb.Append($chars[$b % $chars.Length]) }
    return $sb.ToString()
}

function New-RandomHex {
    param([int]$Bytes = 32)
    $buf = New-Object byte[] $Bytes
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($buf) } finally { $rng.Dispose() }
    return (($buf | ForEach-Object { $_.ToString('x2') }) -join '')
}

function Add-FirewallRuleIfMissing {
    param([string]$Name, [int]$Port, [string]$Protocol = 'TCP')
    $existing = Get-NetFirewallRule -DisplayName $Name -ErrorAction SilentlyContinue
    if ($existing) {
        Write-Ok "防火墙规则已存在：$Name"
        return
    }
    New-NetFirewallRule -DisplayName $Name -Direction Inbound -Action Allow `
        -Protocol $Protocol -LocalPort $Port -Profile Any | Out-Null
    Write-Ok "已开放防火墙端口 $Port ($Name)"
}

function Remove-FirewallRuleIfExists {
    param([string]$Name)
    $r = Get-NetFirewallRule -DisplayName $Name -ErrorAction SilentlyContinue
    if ($r) { Remove-NetFirewallRule -DisplayName $Name -Force; Write-Ok "已移除防火墙规则：$Name" }
}
