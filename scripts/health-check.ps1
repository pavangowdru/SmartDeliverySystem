# Smart Delivery System - Health Check Script (PowerShell)
# Tests all service endpoints to ensure they're running properly

Write-Host "🔍 Smart Delivery System - Health Check" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Function to check service health
function Test-Service {
    param(
        [string]$ServiceName,
        [string]$Url,
        [int]$ExpectedStatus = 200
    )
    
    Write-Host "Checking $ServiceName... " -NoNewline
    
    try {
        $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 10
        $status = $response.StatusCode
        
        if ($status -eq $ExpectedStatus) {
            Write-Host "✓ OK" -ForegroundColor Green -NoNewline
            Write-Host " (HTTP $status)"
        } else {
            Write-Host "✗ FAIL" -ForegroundColor Red -NoNewline
            Write-Host " (HTTP $status)"
            return $false
        }
    }
    catch {
        Write-Host "✗ FAIL" -ForegroundColor Red -NoNewline
        Write-Host " (Connection failed)"
        return $false
    }
    
    return $true
}

# Wait for services to start
Write-Host "Waiting for services to start up..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Check all services
Write-Host ""
Write-Host "Testing service endpoints:"

Test-Service "Eureka Server" "http://localhost:8761/actuator/health"
Test-Service "Config Server" "http://localhost:8888/actuator/health"
Test-Service "API Gateway" "http://localhost:8080/actuator/health"
Test-Service "User Service" "http://localhost:8081/actuator/health"
Test-Service "Restaurant Service" "http://localhost:8082/actuator/health"
Test-Service "Order Service" "http://localhost:8083/actuator/health"
Test-Service "Payment Service" "http://localhost:8084/actuator/health"

Write-Host ""
Write-Host "Testing API endpoints through Gateway:"

# Test user service through gateway
Test-Service "User Auth Endpoint" "http://localhost:8080/user-service/auth"

Write-Host ""
Write-Host "🎉 Health check complete!" -ForegroundColor Green
Write-Host ""
Write-Host "Access points:"
Write-Host "  - Eureka Dashboard: http://localhost:8761" -ForegroundColor Cyan
Write-Host "  - API Gateway: http://localhost:8080" -ForegroundColor Cyan
Write-Host "  - User Service: http://localhost:8080/user-service" -ForegroundColor Cyan
Write-Host "  - Restaurant Service: http://localhost:8080/restaurant-service" -ForegroundColor Cyan
Write-Host "  - Order Service: http://localhost:8080/order-service" -ForegroundColor Cyan
Write-Host "  - Payment Service: http://localhost:8080/payment-service" -ForegroundColor Cyan