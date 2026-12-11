param(
    [string]$ApiDocsUrl = "http://localhost:8080/api-docs",
    [string]$OutputPath = (Join-Path $PSScriptRoot "..\docs\api\openapi.json")
)

$response = Invoke-RestMethod -Uri $ApiDocsUrl -Method Get
$resolvedOutput = [System.IO.Path]::GetFullPath($OutputPath)
$outputDirectory = Split-Path -Parent $resolvedOutput
New-Item -ItemType Directory -Force -Path $outputDirectory | Out-Null
$response | ConvertTo-Json -Depth 100 | Set-Content -LiteralPath $resolvedOutput -Encoding utf8
Write-Output "OpenAPI document saved to $resolvedOutput"
