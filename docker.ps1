# Smart Delivery System - Docker Management Script
# PowerShell script for managing Docker containers on Windows

param(
    [Parameter(Position=0)]
    [string]$Command = "help"
)

function Show-Help {
    Write-Host "Smart Delivery System - Docker Commands" -ForegroundColor Cyan
    Write-Host "=======================================" -ForegroundColor Cyan
    Write-Host "Usage: .\docker.ps1 <command>" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Commands:"
    Write-Host "  build         - Build all Docker images"
    Write-Host "  up            - Start all services (production-like with health checks)"
    Write-Host "  up-simple     - Start all services (simple setup, faster startup)"
    Write-Host "  up-dev        - Start all services with PostgreSQL and Redis"
    Write-Host "  down          - Stop all services"
    Write-Host "  logs          - View logs from all services"
    Write-Host "  clean         - Remove all containers, images, and volumes"
    Write-Host "  restart       - Restart all services"
    Write-Host "  rebuild       - Rebuild images and restart services"
    Write-Host "  status        - Show status of all services"
    Write-Host ""
    Write-Host "Examples:"
    Write-Host "  .\docker.ps1 up-simple    # Quick start for development"
    Write-Host "  .\docker.ps1 logs         # View service logs"
    Write-Host "  .\docker.ps1 down         # Stop all services"
}

function Build-Images {
    Write-Host "Building all Docker images..." -ForegroundColor Green
    docker-compose build
}

function Start-Services {
    Write-Host "Starting all services with health checks..." -ForegroundColor Green
    docker-compose -f deployment/docker/docker-compose.yml up -d
}

function Start-Simple {
    Write-Host "Starting all services (simple setup)..." -ForegroundColor Green
    docker-compose -f deployment/docker/docker-compose.simple.yml up -d
}

function Start-Dev {
    Write-Host "Starting all services with PostgreSQL and Redis..." -ForegroundColor Green
    docker-compose -f deployment/docker/docker-compose.dev.yml up -d
}

function Stop-Services {
    Write-Host "Stopping all services..." -ForegroundColor Yellow
    docker-compose -f deployment/docker/docker-compose.yml down
    docker-compose -f deployment/docker/docker-compose.simple.yml down
    docker-compose -f deployment/docker/docker-compose.dev.yml down
}

function Show-Logs {
    Write-Host "Viewing logs from all services..." -ForegroundColor Green
    docker-compose -f deployment/docker/docker-compose.yml logs -f
}

function Clean-Environment {
    Write-Host "Cleaning up Docker environment..." -ForegroundColor Red
    docker-compose -f deployment/docker/docker-compose.yml down -v --rmi all
    docker-compose -f deployment/docker/docker-compose.simple.yml down -v --rmi all
    docker-compose -f deployment/docker/docker-compose.dev.yml down -v --rmi all
    docker system prune -f
}

function Restart-Services {
    Write-Host "Restarting all services..." -ForegroundColor Yellow
    docker-compose -f deployment/docker/docker-compose.yml restart
}

function Rebuild-Services {
    Write-Host "Rebuilding images and restarting services..." -ForegroundColor Yellow
    docker-compose -f deployment/docker/docker-compose.yml down
    docker-compose -f deployment/docker/docker-compose.yml build --no-cache
    docker-compose -f deployment/docker/docker-compose.yml up -d
}

function Show-Status {
    Write-Host "Service Status:" -ForegroundColor Cyan
    Write-Host "===============" -ForegroundColor Cyan
    docker-compose -f deployment/docker/docker-compose.yml ps
}

# Main command router
switch ($Command.ToLower()) {
    "help" { Show-Help }
    "build" { Build-Images }
    "up" { Start-Services }
    "up-simple" { Start-Simple }
    "up-dev" { Start-Dev }
    "down" { Stop-Services }
    "logs" { Show-Logs }
    "clean" { Clean-Environment }
    "restart" { Restart-Services }
    "rebuild" { Rebuild-Services }
    "status" { Show-Status }
    default { 
        Write-Host "Unknown command: $Command" -ForegroundColor Red
        Write-Host "Use '.\docker.ps1 help' to see available commands." -ForegroundColor Yellow
    }
}