# =====================================================================
# 06 发布应用
#   1) 后端 jar -> C:\toymall\app（用 WinSW 注册成服务 toymall-backend）
#   2) 前端 dist -> C:\toymall\web（由 Nginx 托管）
# 用法：  .\06-deploy-app.ps1
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [string]$ServiceName = 'toymall-backend',
    # 2 核 2G 机器的 JVM 参数，内存再大可以调大 -Xmx
    [string]$JvmOpts = '-Xms96m -Xmx384m -XX:MaxMetaspaceSize=192m -Xss512k -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai'
)

. "$PSScriptRoot\lib\common.ps1"

Assert-Admin
Initialize-DeployLog -AppHome $AppHome
New-DirIfMissing $AppHome

Write-Step "发布应用"

$appDir     = Join-Path $AppHome 'app'
$webDir     = Join-Path $AppHome 'web'
$services   = Join-Path $AppHome 'services'
$winswDir   = Join-Path $AppHome 'tools\winsw'
$confDir    = Join-Path $AppHome 'conf'

New-DirIfMissing $appDir
New-DirIfMissing $webDir
New-DirIfMissing $services
New-DirIfMissing $winswDir
New-DirIfMissing (Join-Path $appDir 'uploads')
New-DirIfMissing (Join-Path $appDir 'logs')

# ---- 0. 前置检查 ----
$javaExe = Join-Path $AppHome 'runtime\jdk17\bin\java.exe'
if (-not (Test-Path $javaExe)) { throw "找不到 JDK：$javaExe，请先运行 01-install-jdk.ps1" }
if (-not (Test-Path (Join-Path $confDir 'application-prod.yml'))) {
    throw "找不到生产配置 $(Join-Path $confDir 'application-prod.yml')，请先运行 05-init-database.ps1"
}

# ---- 1. 释放旧服务 ----
if (Test-ServiceInstalled $ServiceName) {
    Write-Log "停止并卸载旧服务 $ServiceName"
    $oldExe = Join-Path $services "$ServiceName.exe"
    if (Test-Path $oldExe) {
        try { & $oldExe stop 2>&1 | Out-Null } catch { }
        try { & $oldExe uninstall 2>&1 | Out-Null } catch { }
    }
    try { Stop-Service $ServiceName -Force -ErrorAction SilentlyContinue } catch { }
    Start-Sleep -Seconds 2
    try { & sc.exe delete $ServiceName | Out-Null } catch { }
    Start-Sleep -Seconds 1
}
# 兜底：杀掉占用 8080 的 java 进程
$holder = Get-NetTCPConnection -State Listen -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -First 1
if ($holder) {
    $pn = try { (Get-Process -Id $holder.OwningProcess -ErrorAction Stop).ProcessName } catch { '' }
    if ($pn -match 'java') {
        Write-Warn2 "8080 被 java (PID $($holder.OwningProcess)) 占用，先结束它"
        Stop-Process -Id $holder.OwningProcess -Force
        Start-Sleep -Seconds 2
    } else {
        throw "端口 8080 被 $pn 占用，请先释放"
    }
}

# ---- 2. 拷贝后端 jar ----
$jarCandidates = @(
    (Join-Path $PSScriptRoot 'payload\toymall-backend.jar'),
    (Join-Path $PSScriptRoot '..\backend\target\toymall-backend-1.0.0.jar')
)
$jarSrc = $null
foreach ($c in $jarCandidates) { if (Test-Path $c) { $jarSrc = (Resolve-Path $c).Path; break } }
if (-not $jarSrc) { throw "找不到后端 jar，请先执行 mvn package 或把 jar 放到 payload\toymall-backend.jar" }

$jarName = 'toymall-backend.jar'
Copy-Item $jarSrc (Join-Path $appDir $jarName) -Force
$jarSize = [math]::Round((Get-Item (Join-Path $appDir $jarName)).Length / 1MB, 1)
Write-Ok "后端 jar 已部署：$jarName ($jarSize MB)"

# ---- 3. 拷贝前端 dist ----
$distCandidates = @(
    (Join-Path $PSScriptRoot 'payload\web'),
    (Join-Path $PSScriptRoot '..\frontend\dist')
)
$distSrc = $null
foreach ($c in $distCandidates) { if (Test-Path (Join-Path $c 'index.html')) { $distSrc = (Resolve-Path $c).Path; break } }
if (-not $distSrc) { throw "找不到前端 dist，请先执行 npm run build" }

Write-Log "同步前端静态文件 -> $webDir"
Get-ChildItem $webDir -Force | Remove-Item -Recurse -Force -ErrorAction SilentlyContinue
Copy-Item -Path (Join-Path $distSrc '*') -Destination $webDir -Recurse -Force
$fileCount = (Get-ChildItem $webDir -Recurse -File).Count
Write-Ok "前端已部署：$fileCount 个文件"
if (-not (Test-Path (Join-Path $webDir 'index.html'))) { throw "前端部署异常：index.html 不存在" }

# ---- 4. 准备 WinSW ----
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

# ---- 5. 生成服务定义 ----
$svcExe = Join-Path $services "$ServiceName.exe"
$svcXml = Join-Path $services "$ServiceName.xml"

$xml = @"
<service>
  <id>$ServiceName</id>
  <name>ToyMall Backend (Spring Boot)</name>
  <description>Designer Toy Mall 后端，监听 8080，由 Nginx 反向代理</description>

  <executable>$javaExe</executable>
  <arguments>$JvmOpts -jar "$appDir\$jarName" --spring.profiles.active=prod --spring.config.additional-location=file:C:/toymall/conf/</arguments>

  <!-- 必须是 app 目录：WebConfig 用 user.dir 定位 uploads -->
  <workingdirectory>$appDir</workingdirectory>

  <startmode>Automatic</startmode>
  <delayedAutoStart>true</delayedAutoStart>

  <onfailure action="restart" delay="10 sec"/>
  <onfailure action="restart" delay="30 sec"/>
  <resetfailure>1 hour</resetfailure>

  <log mode="roll-by-size">
    <logpath>$appDir\logs\winsw</logpath>
    <sizeThreshold>10240</sizeThreshold>
    <keepFiles>8</keepFiles>
  </log>

  <stoptimeout>30 sec</stoptimeout>
</service>
"@

Copy-Item $winsw $svcExe -Force
[System.IO.File]::WriteAllText($svcXml, $xml, (New-Object System.Text.UTF8Encoding($false)))
Write-Ok "已生成服务定义：$svcXml"

& $svcExe install 2>&1 | ForEach-Object { Write-Log $_ 'WINSW' }
Start-Sleep -Seconds 2
if (-not (Get-Service $ServiceName -ErrorAction SilentlyContinue)) { throw "后端服务注册失败" }
Write-Ok "已注册服务 $ServiceName"

# ---- 6. 启动 ----
Set-Service -Name $ServiceName -StartupType Automatic
Start-Service $ServiceName
Write-Log "等待后端启动（Spring Boot + MyBatis 初始化约 20~40 秒）"

$deadline = (Get-Date).AddSeconds(180)
$up = $false
while ((Get-Date) -lt $deadline) {
    if (Test-TcpPort -Port 8080 -TimeoutMs 1000) { $up = $true; break }
    $svc = Get-Service $ServiceName
    if ($svc.Status -eq 'Stopped') {
        Write-Fail "后端服务已退出，启动失败"
        break
    }
    Start-Sleep -Seconds 2
}

if (-not $up) {
    Write-Host ""
    Write-Host "--- 后端日志（最后 40 行） ---" -ForegroundColor Yellow
    $logs = Get-ChildItem (Join-Path $appDir 'logs') -Filter '*.log' -ErrorAction SilentlyContinue |
            Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($logs) { Get-Content $logs.FullName -Tail 40 }
    else { Write-Host "（没有日志文件）" }
    throw "后端没有监听 8080，请根据上面的日志排查"
}

Write-Ok "后端已在 8080 监听"

# ---- 7. 接口冒烟 ----
Start-Sleep -Seconds 3
$ok = $false
for ($i = 1; $i -le 20; $i++) {
    try {
        $r = Invoke-WebRequest -Uri 'http://127.0.0.1:8080/api/products?page=1&size=1' -UseBasicParsing -TimeoutSec 10
        if ($r.StatusCode -eq 200 -and $r.Content -match '"code"\s*:\s*200') { $ok = $true; break }
    } catch { }
    Start-Sleep -Seconds 2
}

if ($ok) { Write-Ok "接口冒烟通过：GET /api/products -> code 200" }
else { Write-Warn2 "接口 /api/products 未返回预期结果，请手动检查" }

Write-Host ""
Write-Host "下一步：  .\07-verify.ps1" -ForegroundColor Cyan
