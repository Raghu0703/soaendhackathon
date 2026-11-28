$ErrorActionPreference = 'Stop'

$script:checkCount = 0
$script:failureCount = 0
$script:gatewayUrl = 'http://localhost:18088'
$script:token = $null
$script:email = "compose-smoke-$([guid]::NewGuid().ToString('N'))@example.com"
$password = 'ComposeApiTest123'

function Invoke-Check {
    param(
        [string]$Name,
        [scriptblock]$Action
    )

    $script:checkCount++
    try {
        & $Action
        Write-Host "[PASS] $Name" -ForegroundColor Green
    }
    catch {
        $script:failureCount++
        Write-Host "[FAIL] $Name - $($_.Exception.Message)" -ForegroundColor Red
    }
}

$services = @(
    @{ Name = 'Eureka'; Port = 18761; HasSwagger = $false }
    @{ Name = 'Auth'; Port = 18081; HasSwagger = $true }
    @{ Name = 'Books'; Port = 18082; HasSwagger = $true }
    @{ Name = 'Rentals'; Port = 18083; HasSwagger = $true }
    @{ Name = 'Fines'; Port = 18084; HasSwagger = $true }
    @{ Name = 'Notifications'; Port = 18085; HasSwagger = $true }
    @{ Name = 'API Gateway'; Port = 18088; HasSwagger = $false }
)

foreach ($service in $services) {
    $healthUrl = "http://localhost:$($service.Port)/actuator/health"
    Invoke-Check "$($service.Name) health" {
        $health = Invoke-RestMethod -Uri $healthUrl -TimeoutSec 10
        if ($health.status -ne 'UP') {
            throw "Health status was $($health.status)"
        }
    }

    if ($service.HasSwagger) {
        $docsUrl = "http://localhost:$($service.Port)/v3/api-docs"
        Invoke-Check "$($service.Name) OpenAPI" {
            $document = Invoke-RestMethod -Uri $docsUrl -TimeoutSec 10
            if (-not $document.openapi) {
                throw 'OpenAPI document did not contain an openapi version'
            }
        }
    }
}

Invoke-Check 'Register through gateway' {
    $body = @{
        name = 'Compose Smoke Test'
        email = $script:email
        password = $password
        role = 'STUDENT'
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "$script:gatewayUrl/api/auth/register" `
        -Method Post -ContentType 'application/json' -Body $body -TimeoutSec 20
    if (-not $response.token) {
        throw 'Registration response did not contain a token'
    }
    $script:token = $response.token
}

Invoke-Check 'Login through gateway' {
    $body = @{
        email = $script:email
        password = $password
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "$script:gatewayUrl/api/auth/login" `
        -Method Post -ContentType 'application/json' -Body $body -TimeoutSec 20
    if (-not $response.token) {
        throw 'Login response did not contain a token'
    }
    $script:token = $response.token
}

Invoke-Check 'Authenticated books route through gateway' {
    if (-not $script:token) {
        throw 'No JWT is available from the login check'
    }
    $null = Invoke-RestMethod -Uri "$script:gatewayUrl/api/books/branches" `
        -Headers @{ Authorization = "Bearer $script:token" } -TimeoutSec 20
}

Write-Host "`nChecks: $script:checkCount; failed: $script:failureCount"
if ($script:failureCount -gt 0) {
    exit 1
}