$ErrorActionPreference = 'Stop'
$previousApiMode = $env:VITE_API_MODE

try {
    $env:VITE_API_MODE = 'server'
    Push-Location (Join-Path $PSScriptRoot 'frontend')
    try {
        npm.cmd ci
        if ($LASTEXITCODE -ne 0) { throw 'npm ci failed.' }
        npm.cmd run build
        if ($LASTEXITCODE -ne 0) { throw 'Frontend build failed.' }
    } finally {
        Pop-Location
    }

    Push-Location (Join-Path $PSScriptRoot 'backend')
    try {
        mvn.cmd -Pdemo clean package
        if ($LASTEXITCODE -ne 0) { throw 'Demo JAR build failed.' }
    } finally {
        Pop-Location
    }
} finally {
    $env:VITE_API_MODE = $previousApiMode
}
