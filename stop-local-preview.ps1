$ErrorActionPreference = 'SilentlyContinue'

$logDir = Join-Path $PSScriptRoot '.local-preview'

function Find-MySqlBase {
    $candidates = @()
    if ($env:XINGCHA_MYSQL_BASE) { $candidates += $env:XINGCHA_MYSQL_BASE }
    $candidates += 'D:\MySQL\MySQL Server 8.0'
    if ($env:ProgramFiles) { $candidates += (Join-Path $env:ProgramFiles 'MySQL\MySQL Server 8.0') }
    if (${env:ProgramFiles(x86)}) { $candidates += (Join-Path ${env:ProgramFiles(x86)} 'MySQL\MySQL Server 8.0') }
    $mysqladminCommand = Get-Command mysqladmin.exe -ErrorAction SilentlyContinue
    if ($mysqladminCommand) {
        $candidates += (Split-Path -Parent (Split-Path -Parent $mysqladminCommand.Source))
    }
    foreach ($candidate in $candidates) {
        if ($candidate -and (Test-Path -LiteralPath (Join-Path $candidate 'bin\mysqladmin.exe'))) {
            return $candidate
        }
    }
    return $null
}

$mysqlBase = Find-MySqlBase
if ($mysqlBase) {
    $mysqlAdmin = Join-Path $mysqlBase 'bin\mysqladmin.exe'
    & $mysqlAdmin --host=127.0.0.1 --port=13306 --user=root shutdown 2>$null | Out-Null
}

function Stop-ProcessByPidFile([string]$FileName, [string]$ExpectedName) {
    $pidFile = Join-Path $logDir $FileName
    if (-not (Test-Path -LiteralPath $pidFile)) { return }

    $processId = [int](Get-Content -LiteralPath $pidFile -ErrorAction SilentlyContinue)
    $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
    if (-not $process) {
        Remove-Item -LiteralPath $pidFile -Force -ErrorAction SilentlyContinue
        return
    }
    if ($process.ProcessName -ne $ExpectedName) {
        Remove-Item -LiteralPath $pidFile -Force -ErrorAction SilentlyContinue
        return
    }

    Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
    Start-Sleep -Milliseconds 500
    if (-not (Get-Process -Id $processId -ErrorAction SilentlyContinue)) {
        Remove-Item -LiteralPath $pidFile -Force -ErrorAction SilentlyContinue
    }
}

Stop-ProcessByPidFile 'frontend.pid' 'node'
Stop-ProcessByPidFile 'backend.pid' 'java'
Stop-ProcessByPidFile 'mysql.pid' 'mysqld'

Write-Host '本机预览服务已停止。'
