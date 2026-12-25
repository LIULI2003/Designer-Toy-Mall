# =====================================================================
# 01 安装 JDK 17（Adoptium Temurin，免安装 zip 版）
# 装到 C:\toymall\runtime\jdk17，并设置系统级 JAVA_HOME / PATH
# 用法：  .\01-install-jdk.ps1
# =====================================================================
[CmdletBinding()]
param(
    [string]$AppHome = 'C:\toymall',
    [string]$MajorVersion = '17'
)

. "$PSScriptRoot\lib\common.ps1"

Assert-Admin
Initialize-DeployLog -AppHome $AppHome
New-DirIfMissing $AppHome

Write-Step "安装 JDK $MajorVersion"

$runtimeDir = Join-Path $AppHome 'runtime'
$jdkDir     = Join-Path $runtimeDir 'jdk17'
$javaExe    = Join-Path $jdkDir 'bin\java.exe'

if (Test-Path $javaExe) {
    Write-Ok "JDK 已存在，跳过安装"
    Write-Host "  $jdkDir"
    Write-Host "  $(Get-JavaVersionLine -JavaExe $javaExe)"
    exit 0
}

# ---- 下载 ----
$zip = Join-Path $AppHome 'payload\OpenJDK17-windows-x64.zip'
$payloadLocal = Join-Path $PSScriptRoot 'payload\OpenJDK17-windows-x64.zip'

if (Test-Path $payloadLocal) {
    Write-Ok "使用随包离线文件：$payloadLocal"
    $zip = $payloadLocal
} else {
    $urls = @(
        "https://mirrors.tuna.tsinghua.edu.cn/Adoptium/17/jdk/x64/windows/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.zip",
        "https://mirrors.aliyun.com/adoptium/17/jdk/x64/windows/OpenJDK17U-jdk_x64_windows_hotspot_17.0.13_11.zip",
        "https://api.adoptium.net/v3/binary/latest/$MajorVersion/ga/windows/x64/jdk/hotspot/normal/eclipse",
        "https://github.com/adoptium/temurin17-binaries/releases/latest/download/OpenJDK17U-jdk_x64_windows_hotspot.zip"
    )
    Get-RemoteFile -Urls $urls -Destination $zip -MinBytes 50000000 | Out-Null
}

# ---- 解压 ----
$tmp = Join-Path $AppHome 'payload\_jdk_tmp'
if (Test-Path $tmp) { Remove-Item $tmp -Recurse -Force }
New-DirIfMissing $tmp
Expand-PackageZip -ZipPath $zip -Destination $tmp

# zip 里通常有一层 jdk-17.x.x+x 目录，找出来
$inner = Get-ChildItem $tmp -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } | Select-Object -First 1
if (-not $inner) {
    throw "解压后没找到 bin\java.exe，安装包结构异常：$tmp"
}

New-DirIfMissing (Split-Path $jdkDir -Parent)
if (Test-Path $jdkDir) { Remove-Item $jdkDir -Recurse -Force }
Move-Item -Path $inner.FullName -Destination $jdkDir
Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue

if (-not (Test-Path $javaExe)) { throw "JDK 安装失败：$javaExe 不存在" }

# ---- 环境变量 ----
[Environment]::SetEnvironmentVariable('JAVA_HOME', $jdkDir, 'Machine')
$machinePath = [Environment]::GetEnvironmentVariable('Path', 'Machine')
if ($machinePath -notlike "*$jdkDir\bin*") {
    [Environment]::SetEnvironmentVariable('Path', ($jdkDir + '\bin;' + $machinePath), 'Machine')
    Write-Ok "已把 JDK\bin 追加到系统 PATH"
}
$env:JAVA_HOME = $jdkDir
$env:Path = "$jdkDir\bin;" + $env:Path

# ---- 校验 ----
$ver = Get-JavaVersionLine -JavaExe $javaExe
Write-Ok "JDK 安装完成：$jdkDir"
Write-Host ("  {0}" -f $ver)

if ($ver -notmatch '17\.') {
    Write-Warn2 "java -version 输出不是 17，请人工确认：$ver"
}

Write-Host ""
Write-Host "下一步：  .\02-install-mysql.ps1" -ForegroundColor Cyan
