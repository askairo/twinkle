# Twinkle entry. No system installation or execution-policy changes.
$ErrorActionPreference = 'Stop'
if (-not (Get-Command node -ErrorAction SilentlyContinue)) {
    Write-Error 'Twinkle requires Node.js 22.12+ or Node.js 24 LTS.'
    exit 1
}
$root = Split-Path $PSScriptRoot -Parent
$command = if ($args.Count) { $args[0] } else { 'help' }
if (($command -in @('init', 'start', 'up')) -and -not (Test-Path (Join-Path $root 'node_modules/mysql2/package.json'))) {
    if (-not (Get-Command npm -ErrorAction SilentlyContinue)) { Write-Error 'npm is required to install locked project dependencies.'; exit 1 }
    Write-Output '[Twinkle] Installing locked project dependencies; no system software is installed.'
    & npm ci --prefix $root --no-audit --no-fund
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}
& node (Join-Path $PSScriptRoot 'twinkle.mjs') @args
exit $LASTEXITCODE
