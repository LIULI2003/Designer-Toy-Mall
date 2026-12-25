# =====================================================================
# 【在本地开发机运行】预下载所有安装包，做离线部署包
# 生成 deploy\payload\ 目录，连同 deploy 整个目录拷到服务器即可离线安装
# 用法：  .\prepare-payload.ps1
# =====================================================================
[CmdletBinding()]
param(
    [switch]$SkipBig   # 跳过 JDK/MySQL 这类大文件
)

. "$PSScriptRoot\lib\common.ps1"

$payload = Join-Path $PSScriptRoot 'payload'
New-DirIfMissing $payload

Write-Step "预下载部署依赖 -> $payload"

$jobs = @(
    @{
        Name = 'JDK 17 (Temurin)'
        File = 'OpenJDK17-windows-x64.zip'
        Min  = 50000000
        Big  = $true
        Urls = @(
            'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse'
        )
    },
    @{
        Name = 'MySQL 8.0.28'
        File = 'mysql-winx64.zip'
        Min  = 150000000
        Big  = $true
        Urls = @(
            'https://mirrors.aliyun.com/mysql/MySQL-8.0/mysql-8.0.28-winx64.zip',
            'https://mirrors.huaweicloud.com/mysql/Downloads/MySQL-8.0/mysql-8.0.28-winx64.zip'
        )
    },
    @{
        Name = 'VC++ 运行库'
        File = 'vc_redist.x64.exe'
        Min  = 10000000
        Big  = $false
        Urls = @('https://aka.ms/vs/17/release/vc_redist.x64.exe')
    },
    @{
        Name = 'Redis 5.0.14 (Windows)'
        File = 'redis-windows.zip'
        Min  = 5000000
        Big  = $false
        Urls = @('https://github.com/tporadowski/redis/releases/download/v5.0.14.1/Redis-x64-5.0.14.1.zip')
    },
    @{
        Name = 'Nginx 1.26.2'
        File = 'nginx-windows.zip'
        Min  = 1000000
        Big  = $false
        Urls = @('http://nginx.org/download/nginx-1.26.2.zip')
    },
    @{
        Name = 'WinSW 2.12.0'
        File = 'WinSW-x64.exe'
        Min  = 1000000
        Big  = $false
        Urls = @('https://github.com/winsw/winsw/releases/download/v2.12.0/WinSW-x64.exe')
    }
)

foreach ($j in $jobs) {
    if ($SkipBig -and $j.Big) {
        Write-Warn2 "跳过 $($j.Name)（-SkipBig）"
        continue
    }
    $dest = Join-Path $payload $j.File
    try {
        Get-RemoteFile -Urls $j.Urls -Destination $dest -MinBytes $j.Min | Out-Null
    } catch {
        Write-Fail "$($j.Name) 下载失败：$($_.Exception.Message)"
    }
}

# 拷贝 schema.sql
$schema = Join-Path $PSScriptRoot '..\backend\src\main\resources\schema.sql'
if (Test-Path $schema) {
    Copy-Item $schema (Join-Path $payload 'schema.sql') -Force
    Write-Ok "已复制 schema.sql"
}

Write-Host ""
$total = (Get-ChildItem $payload -File | Measure-Object Length -Sum).Sum
Write-Host ("  离线包总大小: {0:N1} MB" -f ($total / 1MB)) -ForegroundColor Cyan
Get-ChildItem $payload -File | Sort-Object Length -Descending |
    Select-Object @{n='文件';e={$_.Name}}, @{n='大小MB';e={[math]::Round($_.Length/1MB,1)}} |
    Format-Table -AutoSize
