#!/bin/bash

# Smart Delivery System - Health Check Script
# Tests all service endpoints to ensure they're running properly

echo "🔍 Smart Delivery System - Health Check"
echo "========================================"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to check service health
check_service() {
    local service_name=$1
    local url=$2
    local expected_status=$3
    
    echo -n "Checking $service_name... "
    
    response=$(curl -s -o /dev/null -w "%{http_code}" "$url" 2>/dev/null)
    
    if [ "$response" -eq "$expected_status" ]; then
        echo -e "${GREEN}✓ OK${NC} (HTTP $response)"
    else
        echo -e "${RED}✗ FAIL${NC} (HTTP $response)"
        return 1
    fi
}

# Wait for services to start
echo "Waiting for services to start up..."
sleep 10

# Check all services
echo ""
echo "Testing service endpoints:"

check_service "Eureka Server" "http://localhost:8761/actuator/health" 200
check_service "Config Server" "http://localhost:8888/actuator/health" 200
check_service "API Gateway" "http://localhost:8080/actuator/health" 200
check_service "User Service" "http://localhost:8081/actuator/health" 200
check_service "Restaurant Service" "http://localhost:8082/actuator/health" 200
check_service "Order Service" "http://localhost:8083/actuator/health" 200
check_service "Payment Service" "http://localhost:8084/actuator/health" 200

echo ""
echo "Testing API endpoints through Gateway:"

# Test user service through gateway
check_service "User Auth Endpoint" "http://localhost:8080/user-service/auth" 200

echo ""
echo "🎉 Health check complete!"
echo ""
echo "Access points:"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - API Gateway: http://localhost:8080"
echo "  - User Service: http://localhost:8080/user-service"
echo "  - Restaurant Service: http://localhost:8080/restaurant-service"
echo "  - Order Service: http://localhost:8080/order-service"
echo "  - Payment Service: http://localhost:8080/payment-service"