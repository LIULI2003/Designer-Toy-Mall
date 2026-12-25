# =====================================================================
# 【在本地开发机运行】构建可上服务器的部署包
#
#   .\build-package.ps1              # 打完整包（含安装器，可离线部署）
#   .\build-package.ps1 -NoPayload   # 只打代码包（服务器能上网，安装器现场下）
#
# 输出：D:\BaiduNetdiskDownload\Designer Toy Mall\dist-package\
#         toymall-deploy-<时间戳>.zip
# =====================================================================
[CmdletBinding()]
param(
    [string]$OutRoot = '',
    [switch]$NoPayload,      # 不预下载安装器（包体小很多）
    [switch]$SkipBuild       # 跳过 mvn/npm 构建，直接用现有产物
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
if ($OutRoot -eq '') { $OutRoot = Join-Path $repoRoot 'dist-package' }

function Step($m) { Write-Host ""; Write-Host "===== $m =====" -ForegroundColor Cyan }
function Ok($m)   { Write-Host "  [OK] $m" -ForegroundColor Green }

$stamp = Get-Date -Format 'yyyyMMdd-HHmm'
$stage = Join-Path $OutRoot "toymall-deploy-$stamp"

Step "1/5 构建后端 jar"
$jar = Join-Path $repoRoot 'backend\target\toymall-backend-1.0.0.jar'
if ($SkipBuild) {
    if (-not (Test-Path $jar)) { throw "没有现成 jar，去掉 -SkipBuild 重新构建" }
    Ok "使用现有 jar"
} else {
    Push-Location (Join-Path $repoRoot 'backend')
    try {
        & mvn -B -DskipTests clean package
        if ($LASTEXITCODE -ne 0) { throw "mvn 构建失败" }
    } finally { Pop-Location }
    Ok "后端 jar 构建完成"
}

Step "2/5 构建前端 dist"
$dist = Join-Path $repoRoot 'frontend\dist'
if ($SkipBuild) {
    if (-not (Test-Path (Join-Path $dist 'index.html'))) { throw "没有现成 dist，去掉 -SkipBuild" }
    Ok "使用现有 dist"
} else {
    Push-Location (Join-Path $repoRoot 'frontend')
    try {
        if (-not (Test-Path 'node_modules')) { & npm install; if ($LASTEXITCODE -ne 0) { throw "npm install 失败" } }
        & npm run build
        if ($LASTEXITCODE -ne 0) { throw "npm run build 失败" }
    } finally { Pop-Location }
    Ok "前端构建完成"
}

Step "3/5 组装部署包 -> $stage"
if (Test-Path $stage) { Remove-Item $stage -Recurse -Force }
New-Item -ItemType Directory -Path $stage -Force | Out-Null

# 脚本与配置
Copy-Item (Join-Path $PSScriptRoot '*.ps1') $stage -Force
Copy-Item (Join-Path $PSScriptRoot 'lib')   $stage -Recurse -Force
Copy-Item (Join-Path $PSScriptRoot 'conf')  $stage -Recurse -Force
$readme = Join-Path $PSScriptRoot 'README.md'
if (Test-Path $readme) { Copy-Item $readme $stage -Force }

# 产物
$payload = Join-Path $stage 'payload'
New-Item -ItemType Directory -Path $payload -Force | Out-Null
Copy-Item $jar (Join-Path $payload 'toymall-backend.jar') -Force
Copy-Item $dist (Join-Path $payload 'web') -Recurse -Force
Copy-Item (Join-Path $repoRoot 'backend\src\main\resources\schema.sql') (Join-Path $payload 'schema.sql') -Force
Ok "jar + dist + schema.sql 已放入 payload"

# 安装器
if (-not $NoPayload) {
    Step "4/5 预下载安装器（离线部署用）"
    & (Join-Path $PSScriptRoot 'prepare-payload.ps1')
} else {
    Step "4/5 跳过安装器（服务器需能访问外网）"
}

Step "5/5 压缩"
$zipPath = Join-Path $OutRoot "toymall-deploy-$stamp.zip"
if (Test-Path $zipPath) { Remove-Item $zipPath -Force }
Compress-Archive -Path (Join-Path $stage '*') -DestinationPath $zipPath -CompressionLevel Optimal
$zipMB = [math]::Round((Get-Item $zipPath).Length / 1MB, 1)
Ok "部署包: $zipPath ($zipMB MB)"

Write-Host ""
Write-Host "用法（服务器上，管理员 PowerShell）：" -ForegroundColor Cyan
Write-Host "  1. 把 zip 解压到 C:\toymall-deploy"
Write-Host "  2. cd C:\toymall-deploy"
Write-Host "  3. .\deploy-all.ps1"
Write-Host ""
Write-Host "若 PowerShell 提示禁止运行脚本，先执行：" -ForegroundColor Yellow
Write-Host "  Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass" -ForegroundColor Yellow
