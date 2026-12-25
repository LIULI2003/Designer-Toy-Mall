# =====================================================================
# 04 安装 Nginx（Windows 版）并用 WinSW 注册为服务
# 装到 C:\toymall\nginx，服务名 toymall-nginx，监听 80
# 用法：  .\04-install-nginx.ps1
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [string]$ServiceName = 'toymall-nginx',
    [string]$NginxVersion = '1.26.2'
)

. "$PSScriptRoot\lib\common.ps1"

Assert-Admin
Initialize-DeployLog -AppHome $AppHome
New-DirIfMissing $AppHome

Write-Step "安装 Nginx $NginxVersion"

$nginxHome = Join-Path $AppHome 'nginx'
$nginxExe  = Join-Path $nginxHome 'nginx.exe'
$services  = Join-Path $AppHome 'services'
$winswDir  = Join-Path $AppHome 'tools\winsw'

# ---- 0. 端口 80 检查 ----
if (Test-TcpPort -Port 80) {
    $conn = Get-NetTCPConnection -State Listen -LocalPort 80 -ErrorAction SilentlyContinue | Select-Object -First 1
    $pname = try { (Get-Process -Id $conn.OwningProcess -ErrorAction Stop).ProcessName } catch { '?' }
    if ($pname -ne 'nginx') {
        throw "端口 80 已被进程 $pname (PID $($conn.OwningProcess)) 占用，Nginx 无法监听。请先停掉它（常见元凶：IIS / W3SVC / 其他 Web 服务）。"
    }
}

# ---- 1. 准备 WinSW ----
New-DirIfMissing $services
New-DirIfMissing $winswDir
$winsw = Join-Path $winswDir 'WinSW-x64.exe'
if (-not (Test-Path $winsw)) {
    $local = Join-Path $PSScriptRoot 'payload\WinSW-x64.exe'
    if (Test-Path $local) { $winsw = $local }
    else {
        Get-RemoteFile -Urls @(
            'https://github.com/winsw/winsw/releases/download/v2.12.0/WinSW-x64.exe',
            'https://ghproxy.net/https://github.com/winsw/winsw/releases/download/v2.12.0/WinSW-x64.exe'
        ) -Destination $winsw -MinBytes 1000000 | Out-Null
    }
}

# ---- 2. 下载并解压 Nginx ----
if (-not (Test-Path $nginxExe)) {
    $zip = Join-Path $AppHome 'payload\nginx-windows.zip'
    $payloadLocal = Join-Path $PSScriptRoot 'payload\nginx-windows.zip'

    if (Test-Path $payloadLocal) {
        Write-Ok "使用随包离线文件：$payloadLocal"
        $zip = $payloadLocal
    } else {
        $urls = @(
            "https://nginx.org/download/nginx-$NginxVersion.zip",
            "https://mirrors.aliyun.com/nginx/nginx-$NginxVersion.zip"
        )
        Get-RemoteFile -Urls $urls -Destination $zip -MinBytes 1000000 | Out-Null
    }

    $tmp = Join-Path $AppHome 'payload\_nginx_tmp'
    if (Test-Path $tmp) { Remove-Item $tmp -Recurse -Force }
    New-DirIfMissing $tmp
    Expand-PackageZip -ZipPath $zip -Destination $tmp

    $inner = Get-ChildItem $tmp -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'nginx.exe') } | Select-Object -First 1
    if (-not $inner) { throw "解压后找不到 nginx.exe" }

    New-DirIfMissing $nginxHome
    Copy-Item -Path (Join-Path $inner.FullName '*') -Destination $nginxHome -Recurse -Force
    Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
    Write-Ok "Nginx 程序文件就位：$nginxHome"
}

# ---- 3. 部署站点配置 ----
$confTemplate = Join-Path $PSScriptRoot 'conf\nginx.conf'
if (-not (Test-Path $confTemplate)) { throw "缺少配置文件：$confTemplate" }
Copy-Item $confTemplate (Join-Path $nginxHome 'conf\nginx.conf') -Force
Write-Ok "已部署站点配置（80 -> 静态前端 + /api 反代 8080）"

# 日志与临时目录
New-DirIfMissing (Join-Path $nginxHome 'logs')
New-DirIfMissing (Join-Path $nginxHome 'temp')

# ---- 4. 配置语法校验 ----
Write-Log "校验 nginx.conf 语法"
$test = & $nginxExe -t -p $nginxHome 2>&1 | Out-String
if ($test -notmatch 'syntax is ok') {
    Write-Host $test
    throw "nginx.conf 语法检查未通过"
}
Write-Ok "nginx.conf 语法检查通过"

# ---- 5. WinSW 服务 ----
$svcExe = Join-Path $services 'toymall-nginx.exe'
$svcXml = Join-Path $services 'toymall-nginx.xml'

$xml = @"
<service>
  <id>$ServiceName</id>
  <name>ToyMall Nginx</name>
  <description>Designer Toy Mall 前端与反向代理（80 端口）</description>
  <executable>$nginxExe</executable>
  <arguments>-p "$nginxHome" -c conf\nginx.conf</arguments>
  <workingdirectory>$nginxHome</workingdirectory>
  <startmode>Automatic</startmode>
  <delayedAutoStart>true</delayedAutoStart>
  <onfailure action="restart" delay="5 sec"/>
  <resetfailure>1 hour</resetfailure>
  <stopexecutable>$nginxExe</stopexecutable>
  <stoparguments>-p "$nginxHome" -s quit</stoparguments>
  <stoptimeout>15 sec</stoptimeout>
  <log mode="roll-by-size">
    <logpath>$nginxHome\logs\winsw</logpath>
    <sizeThreshold>5120</sizeThreshold>
    <keepFiles>4</keepFiles>
  </log>
</service>
"@

# 先停掉可能残留的 nginx 进程
Get-Process -Name nginx -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 500

if (Test-ServiceInstalled $ServiceName) {
    Stop-Service $ServiceName -Force -ErrorAction SilentlyContinue
    & $svcExe uninstall 2>&1 | Out-Null
    Start-Sleep -Seconds 1
}

Copy-Item $winsw $svcExe -Force
[System.IO.File]::WriteAllText($svcXml, $xml, (New-Object System.Text.UTF8Encoding($false)))
& $svcExe install 2>&1 | ForEach-Object { Write-Log $_ 'WINSW' }
Start-Sleep -Seconds 1
if (Get-Service $ServiceName -ErrorAction SilentlyContinue) { Write-Ok "已注册服务 $ServiceName" }
else { throw "Nginx 服务注册失败" }

Start-Service $ServiceName
if (-not (Wait-TcpPort -Port 80 -TimeoutSec 30 -Name 'Nginx')) {
    throw "Nginx 没有监听 80 端口，请查看 $(Join-Path $nginxHome 'logs\error.log')"
}

Add-FirewallRuleIfMissing -Name 'ToyMall-Web-80' -Port 80

Write-Ok "Nginx 已启动：http://127.0.0.1/"
Write-Host ""
Write-Host "下一步：  .\05-init-database.ps1" -ForegroundColor Cyan
