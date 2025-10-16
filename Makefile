# Smart Delivery System - Docker Commands
# Use these commands to manage the Docker environment

.PHONY: help build up down logs clean restart rebuild

# Default target
help:
	@echo "Smart Delivery System - Docker Commands"
	@echo "======================================="
	@echo "build         - Build all Docker images"
	@echo "up            - Start all services (production-like with health checks)"
	@echo "up-simple     - Start all services (simple setup, faster startup)"
	@echo "up-dev        - Start all services with PostgreSQL and Redis"
	@echo "down          - Stop all services"
	@echo "logs          - View logs from all services"
	@echo "clean         - Remove all containers, images, and volumes"
	@echo "restart       - Restart all services"
	@echo "rebuild       - Rebuild images and restart services"
	@echo "status        - Show status of all services"

# Build all images
build:
	@echo "Building all Docker images..."
	docker-compose build

# Start services (default - with health checks)
up:
	@echo "Starting all services with health checks..."
	docker-compose -f deployment/docker/docker-compose.yml up -d

# Start services (simple - faster startup)
up-simple:
	@echo "Starting all services (simple setup)..."
	docker-compose -f deployment/docker/docker-compose.simple.yml up -d

# Start services with external databases
up-dev:
	@echo "Starting all services with PostgreSQL and Redis..."
	docker-compose -f deployment/docker/docker-compose.dev.yml up -d

# Stop all services
down:
	@echo "Stopping all services..."
	docker-compose -f deployment/docker/docker-compose.yml down
	docker-compose -f deployment/docker/docker-compose.simple.yml down
	docker-compose -f deployment/docker/docker-compose.dev.yml down

# View logs
logs:
	@echo "Viewing logs from all services..."
	docker-compose -f deployment/docker/docker-compose.yml logs -f

# Clean everything
clean:
	@echo "Cleaning up Docker environment..."
	docker-compose -f deployment/docker/docker-compose.yml down -v --rmi all
	docker-compose -f deployment/docker/docker-compose.simple.yml down -v --rmi all
	docker-compose -f deployment/docker/docker-compose.dev.yml down -v --rmi all
	docker system prune -f

# Restart services
restart:
	@echo "Restarting all services..."
	docker-compose -f deployment/docker/docker-compose.yml restart

# Rebuild and restart
rebuild:
	@echo "Rebuilding images and restarting services..."
	docker-compose -f deployment/docker/docker-compose.yml down
	docker-compose -f deployment/docker/docker-compose.yml build --no-cache
	docker-compose -f deployment/docker/docker-compose.yml up -d

# Show status
status:
	@echo "Service Status:"
	@echo "==============="
	docker-compose -f deployment/docker/docker-compose.yml ps