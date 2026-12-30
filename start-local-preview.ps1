$ErrorActionPreference = 'Stop'

$ProjectRoot = $PSScriptRoot
$BackendDir = Join-Path $ProjectRoot 'backend'
$FrontendDir = Join-Path $ProjectRoot 'frontend'
$LogDir = Join-Path $ProjectRoot '.local-preview'
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
function Import-LocalEnv([string]$Path) {
    foreach ($line in Get-Content -LiteralPath $Path -Encoding UTF8) {
        $trimmed = $line.Trim()
        if (-not $trimmed -or $trimmed.StartsWith('#')) { continue }
        $separator = $trimmed.IndexOf('=')
        if ($separator -lt 1) { continue }
        $name = $trimmed.Substring(0, $separator).Trim()
        $value = $trimmed.Substring($separator + 1).Trim()
        if (($value.StartsWith('"') -and $value.EndsWith('"')) -or
            ($value.StartsWith("'") -and $value.EndsWith("'"))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        [System.Environment]::SetEnvironmentVariable($name, $value, 'Process')
    }
}

$localEnvFile = Join-Path $ProjectRoot 'deploy\.env'
if (Test-Path -LiteralPath $localEnvFile) {
    Import-LocalEnv $localEnvFile
}

function Test-LocalPort([int]$Port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect('127.0.0.1', $Port, $null, $null)
        if (-not $async.AsyncWaitHandle.WaitOne(400)) { return $false }
        $client.EndConnect($async)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Wait-LocalPort([int]$Port, [int]$TimeoutSeconds) {
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        if (Test-LocalPort $Port) { return $true }
        Start-Sleep -Milliseconds 500
    }
    return $false
}

function Get-ListenerPid([int]$Port) {
    $netstatLines = netstat -ano -p tcp 2>$null
    foreach ($line in $netstatLines) {
        if ($line -match "^\s*TCP\s+\S+:$Port\s+\S+\s+LISTENING\s+(\d+)\s*$") {
            return [int]$Matches[1]
        }
    }
    return $null
}

function Write-ListenerPid([int]$Port, [string]$FileName, [int]$FallbackPid) {
    $listenerPid = Get-ListenerPid $Port
    if (-not $listenerPid) { $listenerPid = $FallbackPid }
    Set-Content -LiteralPath (Join-Path $LogDir $FileName) -Value $listenerPid -Encoding ASCII
}

function Find-MySqlBase {
    $candidates = @()
    if ($env:XINGCHA_MYSQL_BASE) { $candidates += $env:XINGCHA_MYSQL_BASE }
    $candidates += 'D:\MySQL\MySQL Server 8.0'
    if ($env:ProgramFiles) { $candidates += (Join-Path $env:ProgramFiles 'MySQL\MySQL Server 8.0') }
    if (${env:ProgramFiles(x86)}) { $candidates += (Join-Path ${env:ProgramFiles(x86)} 'MySQL\MySQL Server 8.0') }
    $mysqldCommand = Get-Command mysqld.exe -ErrorAction SilentlyContinue
    if ($mysqldCommand) {
        $candidates += (Split-Path -Parent (Split-Path -Parent $mysqldCommand.Source))
    }
    foreach ($candidate in $candidates) {
        if ($candidate -and (Test-Path -LiteralPath (Join-Path $candidate 'bin\mysqld.exe'))) {
            return $candidate
        }
    }
    return $null
}

# 本机预览使用的 MySQL 8。数据目录在项目内，MySQL 通过 ASCII 目录联接访问，
# 避免路径中有中文时 MySQL 无法启动；移动项目后脚本会自动更新联接目标。
$mysqlBase = Find-MySqlBase
if (-not $mysqlBase) {
    throw '找不到 MySQL 8，请安装 MySQL 8，或设置 XINGCHA_MYSQL_BASE 指向 MySQL 安装目录'
}
$mysqlExe = Join-Path $mysqlBase 'bin\mysqld.exe'
$mysqlData = Join-Path $ProjectRoot 'local-data\mysql'
$junctionRoot = if ($env:PUBLIC) { Join-Path $env:PUBLIC 'xingcha-mall' } else { Join-Path $env:LOCALAPPDATA 'xingcha-mall' }
$mysqlJunction = Join-Path $junctionRoot 'mysql-data'

if (-not (Test-LocalPort 13306)) {
    if (-not (Test-Path -LiteralPath $mysqlData)) {
        throw "找不到项目内数据库目录：$mysqlData，请确认 local-data 目录随项目一起移动"
    }

    New-Item -ItemType Directory -Force -Path $junctionRoot | Out-Null
    if (Test-Path -LiteralPath $mysqlJunction) {
        cmd /c rmdir "$mysqlJunction" 2>$null | Out-Null
    }
    cmd /c mklink /J "$mysqlJunction" "$mysqlData" 2>$null | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "无法创建数据库目录联接：$mysqlJunction"
    }

    $mysqlProcess = Start-Process -FilePath $mysqlExe -ArgumentList @(
        '--no-defaults',
        "--basedir=`"$mysqlBase`"",
        "--datadir=`"$mysqlJunction`"",
        '--port=13306',
        '--bind-address=127.0.0.1',
        '--console'
    ) -WindowStyle Hidden `
      -RedirectStandardOutput (Join-Path $LogDir 'mysql.out.log') `
      -RedirectStandardError (Join-Path $LogDir 'mysql.err.log') -PassThru

    if (-not (Wait-LocalPort 13306 30)) {
        throw 'MySQL 启动失败，请查看 .local-preview/mysql.err.log'
    }
    Write-ListenerPid 13306 'mysql.pid' $mysqlProcess.Id
}

# 后端 Spring Boot（8080）
$jar = Join-Path $BackendDir 'target\xingcha-mall-backend-0.0.1-SNAPSHOT.jar'
if (-not (Test-LocalPort 8080)) {
    if (-not (Test-Path -LiteralPath $jar)) {
        throw "找不到后端 jar：$jar，请先构建后端"
    }

    $javaCandidates = @()
    if ($env:JAVA_HOME) { $javaCandidates += (Join-Path $env:JAVA_HOME 'bin\java.exe') }
    $javaCommand = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCommand) { $javaCandidates += $javaCommand.Source }
    $java = $javaCandidates | Where-Object { $_ -and (Test-Path -LiteralPath $_) } | Select-Object -First 1
    if (-not $java) { throw '找不到 Java，请在 PATH 中配置 JDK 17+ 的 java' }

    $env:DB_HOST = '127.0.0.1'
    $env:DB_PORT = '13306'
    $env:DB_NAME = 'xingcha_mall'
    $env:DB_USERNAME = 'root'
    $env:DB_PASSWORD = ''
    if ($env:XINGCHA_ADMIN_USERNAME) { $env:ADMIN_USERNAME = $env:XINGCHA_ADMIN_USERNAME }
    if ($env:XINGCHA_ADMIN_PASSWORD) { $env:ADMIN_PASSWORD = $env:XINGCHA_ADMIN_PASSWORD }

    $backendProcess = Start-Process -FilePath $java -ArgumentList @(
        '-jar', $jar, '--server.port=8080'
    ) -WorkingDirectory $BackendDir -WindowStyle Hidden `
      -RedirectStandardOutput (Join-Path $LogDir 'backend.out.log') `
      -RedirectStandardError (Join-Path $LogDir 'backend.err.log') -PassThru

    if (-not (Wait-LocalPort 8080 45)) {
        throw '后端启动失败，请查看 .local-preview/backend.err.log'
    }
    Write-ListenerPid 8080 'backend.pid' $backendProcess.Id
}

# 前端 Vite（5173，配置已监听 0.0.0.0）
$nodeCandidates = @()
if ($env:XINGCHA_NODE) { $nodeCandidates += $env:XINGCHA_NODE }
$nodeCandidates += (Join-Path $env:USERPROFILE '.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\node\bin\node.exe')
$nodeCommand = Get-Command node -ErrorAction SilentlyContinue
if ($nodeCommand) { $nodeCandidates += $nodeCommand.Source }
$node = $nodeCandidates | Where-Object { $_ -and (Test-Path -LiteralPath $_) } | Select-Object -First 1

if (-not (Test-LocalPort 5173)) {
    if (-not $node) { throw '找不到 Node.js，请在 PATH 中配置 Node 20.19+' }
    $vite = Join-Path $FrontendDir 'node_modules\vite\bin\vite.js'
    if (-not (Test-Path -LiteralPath $vite)) {
        throw '前端依赖未安装，请先在 frontend 目录执行 pnpm install'
    }

    $frontendProcess = Start-Process -FilePath $node -ArgumentList @($vite) -WorkingDirectory $FrontendDir -WindowStyle Hidden `
      -RedirectStandardOutput (Join-Path $LogDir 'frontend.out.log') `
      -RedirectStandardError (Join-Path $LogDir 'frontend.err.log') -PassThru

    if (-not (Wait-LocalPort 5173 30)) {
        throw '前端启动失败，请查看 .local-preview/frontend.err.log'
    }
    Write-ListenerPid 5173 'frontend.pid' $frontendProcess.Id
}

Write-Host ''
Write-Host '网站已启动：http://localhost:5173/'
Write-Host '后端接口：http://localhost:8080/'
Write-Host '本机数据库：127.0.0.1:13306'
Write-Host '数据库目录：local-data\mysql'
Write-Host '日志目录：.local-preview'
Write-Host ''
Start-Process 'http://localhost:5173/'
