# =====================================================================
# 07 部署后验收（只读检查，不修改任何东西）
# 用法：  .\07-verify.ps1
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [string]$BaseUrl = 'http://127.0.0.1'
)

. "$PSScriptRoot\lib\common.ps1"

Initialize-DeployLog -AppHome $AppHome

Write-Step "部署验收"

$pass = 0
$fail = 0

function Check {
    param([string]$Name, [scriptblock]$Test)
    try {
        $result = & $Test
        if ($result -eq $true) {
            Write-Host ("  [PASS] {0}" -f $Name) -ForegroundColor Green
            $script:pass++
        } else {
            Write-Host ("  [FAIL] {0}  -> {1}" -f $Name, $result) -ForegroundColor Red
            $script:fail++
        }
    } catch {
        Write-Host ("  [FAIL] {0}  -> {1}" -f $Name, $_.Exception.Message) -ForegroundColor Red
        $script:fail++
    }
}

Write-Host ""
Write-Host "--- 服务状态 ---" -ForegroundColor Cyan
foreach ($svc in 'ToyMall-MySQL', 'ToyMall-Redis', 'toymall-backend', 'toymall-nginx') {
    Check "服务 $svc 正在运行" {
        $s = Get-Service -Name $svc -ErrorAction SilentlyContinue
        if (-not $s) { return "服务未安装" }
        if ($s.Status -ne 'Running') { return "状态 $($s.Status)" }
        return $true
    }
}

Write-Host ""
Write-Host "--- 端口监听 ---" -ForegroundColor Cyan
Check "3306 MySQL"  { if (Test-TcpPort -Port 3306) { $true } else { '未监听' } }
Check "6379 Redis"  { if (Test-TcpPort -Port 6379) { $true } else { '未监听' } }
Check "8080 后端"   { if (Test-TcpPort -Port 8080) { $true } else { '未监听' } }
Check "80 Nginx"    { if (Test-TcpPort -Port 80)   { $true } else { '未监听' } }

Write-Host ""
Write-Host "--- 数据库 ---" -ForegroundColor Cyan
Check "toymall 库可查商品" {
    $state = Get-InstallState -AppHome $AppHome
    if (-not $state) { return "没有 install-state.json" }
    $mysqlCli = Join-Path $AppHome 'mysql\bin\mysql.exe'
    $out = & $mysqlCli "--host=127.0.0.1" "--user=$($state.DbUser)" "--password=$($state.DbPassword)" "--database=$($state.DbName)" "--skip-column-names" "--execute=SELECT COUNT(*) FROM products;" 2>&1
    if ($LASTEXITCODE -ne 0) { return "查询失败：$out" }
    if ([int]("$out".Trim()) -lt 1) { return "products 表没有数据" }
    return $true
}

Write-Host ""
Write-Host "--- HTTP 接口（后端直连 8080）---" -ForegroundColor Cyan
foreach ($ep in '/api/products?page=1&size=5', '/api/categories', '/api/banners') {
    Check "GET $ep" {
        $r = Invoke-WebRequest -Uri "http://127.0.0.1:8080$ep" -UseBasicParsing -TimeoutSec 15
        if ($r.StatusCode -ne 200) { return "HTTP $($r.StatusCode)" }
        if ($r.Content -notmatch '"code"\s*:\s*200') { return "返回体 code 不是 200" }
        return $true
    }
}

Write-Host ""
Write-Host "--- 前端与反代（走 Nginx 80）---" -ForegroundColor Cyan
Check "首页 / 返回 200" {
    $r = Invoke-WebRequest -Uri "$BaseUrl/" -UseBasicParsing -TimeoutSec 15
    if ($r.StatusCode -ne 200) { return "HTTP $($r.StatusCode)" }
    if ($r.Content -notmatch '<div id="app"') { return "首页内容不像前端页面" }
    return $true
}
Check "SPA 路由兜底 /products/1" {
    $r = Invoke-WebRequest -Uri "$BaseUrl/products/1" -UseBasicParsing -TimeoutSec 15
    if ($r.StatusCode -ne 200) { return "HTTP $($r.StatusCode)" }
    if ($r.Content -notmatch '<div id="app"') { return "没有回退到 index.html" }
    return $true
}
Check "静态资源 /assets/ 可访问" {
    $idx = Invoke-WebRequest -Uri "$BaseUrl/" -UseBasicParsing -TimeoutSec 15
    $m = [regex]::Match($idx.Content, '/assets/[^"'']+\.js')
    if (-not $m.Success) { return "首页里没找到 assets 引用" }
    $r = Invoke-WebRequest -Uri "$BaseUrl$($m.Value)" -UseBasicParsing -TimeoutSec 20
    if ($r.StatusCode -ne 200) { return "HTTP $($r.StatusCode)" }
    return $true
}
Check "反代 /api 通（经 Nginx）" {
    $r = Invoke-WebRequest -Uri "$BaseUrl/api/products?page=1&size=5" -UseBasicParsing -TimeoutSec 20
    if ($r.StatusCode -ne 200) { return "HTTP $($r.StatusCode)" }
    if ($r.Content -notmatch '"code"\s*:\s*200') { return "返回体 code 不是 200" }
    return $true
}
Check "商品图片可访问" {
    $r = Invoke-WebRequest -Uri "$BaseUrl/api/products?page=1&size=1" -UseBasicParsing -TimeoutSec 20
    $m = [regex]::Match($r.Content, '/productimages/[^"'']+')
    if (-not $m.Success) { return "商品数据里没有 /productimages 图片路径（跳过）" }
    $img = Invoke-WebRequest -Uri "$BaseUrl$($m.Value)" -UseBasicParsing -TimeoutSec 20
    if ($img.StatusCode -ne 200) { return "HTTP $($img.StatusCode)" }
    return $true
}

Write-Host ""
Write-Host "--- 内存占用 ---" -ForegroundColor Cyan
$total = 0
foreach ($p in 'mysqld', 'java', 'redis-server', 'nginx') {
    $procs = Get-Process -Name $p -ErrorAction SilentlyContinue
    if ($procs) {
        $mb = [math]::Round((($procs | Measure-Object WorkingSet64 -Sum).Sum) / 1MB, 0)
        $total += $mb
        Write-Host ("  {0,-14}: {1,6} MB  ({2} 个进程)" -f $p, $mb, $procs.Count)
    }
}
$os = Get-CimInstance Win32_OperatingSystem
$usedPct = [math]::Round((1 - ($os.FreePhysicalMemory / $os.TotalVisibleMemorySize)) * 100, 1)
Write-Host ("  {0,-14}: {1,6} MB" -f '合计', $total) -ForegroundColor Cyan
Write-Host ("  物理内存使用率: {0}%  (总 {1:N1} GB / 可用 {2:N1} GB)" -f $usedPct, ($os.TotalVisibleMemorySize/1MB), ($os.FreePhysicalMemory/1MB))
if ($usedPct -gt 90) { Write-Warn2 "内存吃紧，建议扩容到 4 GB，或调小 -Xmx / innodb_buffer_pool_size" }

Write-Host ""
Write-Host "================ 结果 ================" -ForegroundColor Cyan
Write-Host ("  通过: {0}    失败: {1}" -f $pass, $fail) -ForegroundColor $(if ($fail -eq 0) { 'Green' } else { 'Yellow' })

$ips = Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -notlike '127.*' -and $_.IPAddress -notlike '169.254.*' } | Select-Object -ExpandProperty IPAddress
Write-Host ""
Write-Host "  访问地址：" -ForegroundColor Green
foreach ($ip in $ips) { Write-Host ("    http://{0}/" -f $ip) }
Write-Host "    后台: http://<服务器IP>/admin   商家: /seller"
Write-Host ""
if ($fail -eq 0) { Write-Host "  部署完成，全部检查通过。" -ForegroundColor Green }
else { Write-Host "  有 $fail 项未通过，请按上面的提示排查（日志在 $AppHome\app\logs 和 $AppHome\nginx\logs）。" -ForegroundColor Yellow }
