# =====================================================================
# 00 环境体检
# 只读操作，不安装任何东西。先跑这个，看清服务器现状再动手。
# 用法：  .\00-preflight.ps1
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall'
)

. "$PSScriptRoot\lib\common.ps1"

Write-Step "ToyMall 部署环境体检"

$os  = Get-CimInstance Win32_OperatingSystem
$cs  = Get-CimInstance Win32_ComputerSystem
$cpu = Get-CimInstance Win32_Processor | Select-Object -First 1

$totalGB = [math]::Round($cs.TotalPhysicalMemory / 1GB, 2)
$freeGB  = [math]::Round($os.FreePhysicalMemory / 1MB, 2)
$disk    = Get-CimInstance Win32_LogicalDisk -Filter "DeviceID='C:'"
$diskFreeGB = [math]::Round($disk.FreeSpace / 1GB, 1)

Write-Host ""
Write-Host "--- 系统 ---" -ForegroundColor Cyan
Write-Host ("  操作系统 : {0}" -f $os.Caption)
Write-Host ("  版本     : {0} (Build {1})" -f $os.Version, $os.BuildNumber)
Write-Host ("  架构     : {0}" -f $os.OSArchitecture)
Write-Host ("  CPU      : {0} 核  {1}" -f $cs.NumberOfLogicalProcessors, $cpu.Name)
Write-Host ("  内存     : 总 {0} GB / 可用 {1} GB" -f $totalGB, $freeGB)
Write-Host ("  C盘      : 总 {0} GB / 可用 {1} GB" -f ([math]::Round($disk.Size/1GB,1)), $diskFreeGB)
Write-Host ("  PS 版本  : {0}" -f $PSVersionTable.PSVersion.ToString())

Write-Host ""
Write-Host "--- 权限 ---" -ForegroundColor Cyan
$id = [Security.Principal.WindowsIdentity]::GetCurrent()
$pr = New-Object Security.Principal.WindowsPrincipal($id)
$isAdmin = $pr.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
Write-Host ("  当前用户 : {0}" -f $id.Name)
if ($isAdmin) { Write-Host "  管理员   : 是" -ForegroundColor Green }
else { Write-Host "  管理员   : 否  <-- 必须用管理员身份运行后续脚本" -ForegroundColor Red }

Write-Host ""
Write-Host "--- 已装组件 ---" -ForegroundColor Cyan
$javaCmd = Get-Command java.exe -ErrorAction SilentlyContinue
if ($javaCmd) {
    Write-Host ("  Java     : {0}" -f $javaCmd.Source)
    Write-Host ("             {0}" -f (Get-JavaVersionLine -JavaExe $javaCmd.Source))
}
else {
    $jdkDir = Join-Path $AppHome 'runtime\jdk17'
    if (Test-Path (Join-Path $jdkDir 'bin\java.exe')) {
        Write-Host ("  Java     : 未在 PATH，但已装在 {0}" -f $jdkDir) -ForegroundColor Yellow
    } else {
        Write-Host "  Java     : 未安装" -ForegroundColor Yellow
    }
}

foreach ($svc in 'ToyMall-MySQL','ToyMall-Redis','toymall-backend','toymall-nginx','MySQL80','MySQL82','Redis','W3SVC') {
    $s = Get-Service -Name $svc -ErrorAction SilentlyContinue
    if ($s) {
        $c = if ($s.Status -eq 'Running') { 'Green' } else { 'Yellow' }
        Write-Host ("  服务 {0,-16}: {1}" -f $svc, $s.Status) -ForegroundColor $c
    }
}
if (-not (Get-Service -Name 'ToyMall-MySQL' -ErrorAction SilentlyContinue) -and
    -not (Get-Service -Name 'MySQL80' -ErrorAction SilentlyContinue) -and
    -not (Get-Service -Name 'MySQL82' -ErrorAction SilentlyContinue)) {
    Write-Host "  服务 MySQL       : 未安装" -ForegroundColor Yellow
}
if (-not (Get-Service -Name 'ToyMall-Redis' -ErrorAction SilentlyContinue) -and
    -not (Get-Service -Name 'Redis' -ErrorAction SilentlyContinue)) {
    Write-Host "  服务 Redis       : 未安装" -ForegroundColor Yellow
}
if (-not (Get-Service -Name 'toymall-nginx' -ErrorAction SilentlyContinue)) {
    Write-Host "  服务 Nginx       : 未安装" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "--- 端口占用 ---" -ForegroundColor Cyan
foreach ($port in 80, 8080, 3306, 6379) {
    $conn = Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($conn) {
        $procName = try { (Get-Process -Id $conn.OwningProcess -ErrorAction Stop).ProcessName } catch { '?' }
        Write-Host ("  端口 {0,-5}: 已被占用 (PID {1} / {2})" -f $port, $conn.OwningProcess, $procName) -ForegroundColor Yellow
    } else {
        Write-Host ("  端口 {0,-5}: 空闲" -f $port) -ForegroundColor Green
    }
}

Write-Host ""
Write-Host "--- 外网连通性 ---" -ForegroundColor Cyan
$targets = @(
    @{ Name = '阿里云镜像'; Host = 'mirrors.aliyun.com' },
    @{ Name = 'GitHub';     Host = 'github.com' },
    @{ Name = 'Adoptium';   Host = 'api.adoptium.net' }
)
$anyNet = $false
foreach ($t in $targets) {
    $ok = Test-TcpPort -ComputerName $t.Host -Port 443 -TimeoutMs 3000
    if ($ok) { $anyNet = $true; Write-Host ("  {0,-12}: 可达" -f $t.Name) -ForegroundColor Green }
    else     { Write-Host ("  {0,-12}: 不可达" -f $t.Name) -ForegroundColor Red }
}

Write-Host ""
Write-Host "--- 结论 ---" -ForegroundColor Cyan
$blockers = @()
if (-not $isAdmin) { $blockers += "不是管理员权限，后续安装脚本无法执行" }
if ($totalGB -lt 3) { $blockers += ("内存仅 {0} GB，MySQL + Java + Redis 同时运行余量很小（脚本已按小内存调优，但仍建议升到 4 GB）" -f $totalGB) }
if ($diskFreeGB -lt 8) { $blockers += ("C盘可用空间仅 {0} GB，安装 MySQL/运行时至少需要 8 GB" -f $diskFreeGB) }
if (-not $anyNet) { $blockers += "服务器不能访问外网，无法自动下载安装包（需要用离线包）" }

if ($blockers.Count -eq 0) {
    Write-Host "  环境满足一键部署条件。" -ForegroundColor Green
} else {
    foreach ($b in $blockers) { Write-Host ("  ! {0}" -f $b) -ForegroundColor Yellow }
}

Write-Host ""
Write-Host "下一步：  .\01-install-jdk.ps1" -ForegroundColor Cyan
