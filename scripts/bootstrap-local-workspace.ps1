# Creates gitignored local files for agents and chat @ mentions. Safe to run after clone.
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot

$template = Join-Path $root "docs\technical\finora.env.template"
$example = Join-Path $root "finora.env.example"
$envFile = Join-Path $root "finora.env"

if (-not (Test-Path $template)) {
    Write-Warning "Missing $template — restore docs/ locally (not in Git remote)."
    exit 1
}

if (-not (Test-Path $example)) {
    Copy-Item $template $example
    Write-Host "Created finora.env.example (gitignored)."
}

if (-not (Test-Path $envFile)) {
    Copy-Item $example $envFile
    Write-Host "Created finora.env — edit credentials before run."
} else {
    Write-Host "finora.env already exists; left unchanged."
}

Write-Host "docs/ and finora.env.example stay local-only; Git will not push them."