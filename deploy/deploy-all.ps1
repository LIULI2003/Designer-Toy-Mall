# =====================================================================
# 一键部署编排器
#
# 全新服务器（推荐）：
#   .\deploy-all.ps1
#
# 只更新应用（改了代码，重发 jar + 前端）：
#   .\deploy-all.ps1 -SkipInstall
#
# 只重跑体检：
#   .\deploy-all.ps1 -Only 00
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [switch]$SkipInstall,     # 跳过 01~05（组件已装好，只发应用）
    [switch]$Force,           # 允许重建数据库
    [string]$Only = ''        # 只跑某一步：00/01/02/03/04/05/06/07
)

. "$PSScriptRoot\lib\common.ps1"

Assert-Admin
Initialize-DeployLog -AppHome $AppHome

$startTime = Get-Date

function Invoke-Step {
    param([string]$Script, [hashtable]$Params = @{})
    $path = Join-Path $PSScriptRoot $Script
    if (-not (Test-Path $path)) { throw "缺少脚本：$path" }
    Write-Host ""
    Write-Host ("#" * 70) -ForegroundColor DarkGray
    Write-Host ("#  执行 $Script") -ForegroundColor DarkGray
    Write-Host ("#" * 70) -ForegroundColor DarkGray

    $common = @{ AppHome = $AppHome }
    foreach ($k in $Params.Keys) { $common[$k] = $Params[$k] }

    $sw = [Diagnostics.Stopwatch]::StartNew()
    $global:LASTEXITCODE = 0
    & $path @common
    $code = $LASTEXITCODE
    $sw.Stop()
    if ($code -ne 0 -and $null -ne $code) {
        throw "$Script 执行失败（退出码 $code）"
    }
    Write-Ok ("$Script 完成，用时 {0:N0}s" -f $sw.Elapsed.TotalSeconds)
}

Write-Host ""
Write-Host "  ToyMall 一键部署" -ForegroundColor Cyan
Write-Host "  目标目录: $AppHome" -ForegroundColor Gray
Write-Host ("  开始时间: {0}" -f $startTime.ToString('yyyy-MM-dd HH:mm:ss')) -ForegroundColor Gray

try {
    if ($Only -ne '') {
        $map = @{
            '00' = '00-preflight.ps1';       '01' = '01-install-jdk.ps1'
            '02' = '02-install-mysql.ps1';   '03' = '03-install-redis.ps1'
            '04' = '04-install-nginx.ps1';   '05' = '05-init-database.ps1'
            '06' = '06-deploy-app.ps1';      '07' = '07-verify.ps1'
        }
        if (-not $map.ContainsKey($Only)) { throw "-Only 只能是 00~07" }
        $p = @{}
        if ($Only -eq '05' -and $Force) { $p['Force'] = $true }
        Invoke-Step -Script $map[$Only] -Params $p
    }
    else {
        Invoke-Step -Script '00-preflight.ps1'

        if (-not $SkipInstall) {
            Invoke-Step -Script '01-install-jdk.ps1'
            Invoke-Step -Script '02-install-mysql.ps1'
            Invoke-Step -Script '03-install-redis.ps1'
            Invoke-Step -Script '04-install-nginx.ps1'

            $p = @{}
            if ($Force) { $p['Force'] = $true }
            Invoke-Step -Script '05-init-database.ps1' -Params $p
        }
        else {
            Write-Warn2 "已指定 -SkipInstall，跳过 01~05（组件与数据库不动）"
        }

        Invoke-Step -Script '06-deploy-app.ps1'
        Invoke-Step -Script '07-verify.ps1'
    }

    $elapsed = (Get-Date) - $startTime
    Write-Host ""
    Write-Host ("  部署流程结束，总用时 {0:N0} 分 {1:N0} 秒" -f $elapsed.TotalMinutes, $elapsed.Seconds) -ForegroundColor Green
    Write-Host ("  部署日志: {0}" -f $script:LogFile) -ForegroundColor Gray
}
catch {
    Write-Host ""
    Write-Host "  部署中断" -ForegroundColor Red
    Write-Host ("  {0}" -f $_.Exception.Message) -ForegroundColor Red
    Write-Host ""
    Write-Host "  排查建议：" -ForegroundColor Yellow
    Write-Host "    - 后端日志: $AppHome\app\logs" -ForegroundColor Yellow
    Write-Host "    - MySQL   : $AppHome\mysql\data\error.log" -ForegroundColor Yellow
    Write-Host "    - Nginx   : $AppHome\nginx\logs\error.log" -ForegroundColor Yellow
    Write-Host "    - 看服务  : Get-Service ToyMall-*" -ForegroundColor Yellow
    exit 1
}
