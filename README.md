# Smart Delivery System

A microservices-based food delivery system built with Spring Boot, Spring Cloud Gateway, and Eureka service discovery.

## 🏗️ Architecture

- **API Gateway**: Routes requests and handles authentication
- **Config Server**: Centralized configuration management
- **Eureka Server**: Service discovery and registration
- **User Service**: User management and authentication
- **Restaurant Service**: Restaurant and menu management
- **Order Service**: Order processing with circuit breaker patterns
- **Payment Service**: Payment processing and transaction management

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Git

### 🐳 Docker Setup (Recommended)

The easiest way to run the entire system:

#### Option 1: Simple Setup (Fastest)

```bash
# Clone the repository
git clone <repository-url>
cd SmartDeliverySystem

# Start all services with H2 databases
docker-compose -f deployment/docker/docker-compose.simple.yml up -d

# Or use the PowerShell script (Windows)
.\docker.ps1 up-simple
```

#### Option 2: Production-like Setup

```bash
# Start with health checks and proper service dependencies
docker-compose -f deployment/docker/docker-compose.yml up -d

# Or use the script
.\docker.ps1 up
```

#### Option 3: Development Setup with External Databases

```bash
# Start with PostgreSQL and Redis
docker-compose -f deployment/docker/docker-compose.dev.yml up -d

# Or use the script
.\docker.ps1 up-dev
```

#### Docker Management Commands

```bash
# Windows PowerShell
.\docker.ps1 status    # Check service status
.\docker.ps1 logs      # View logs
.\docker.ps1 down      # Stop all services
.\docker.ps1 clean     # Clean up everything

# Linux/Mac (if you have make)
make up-simple         # Start simple setup
make status           # Check status
make logs             # View logs
make down             # Stop services
```

### 🔧 Manual Setup (Alternative)

If you prefer to run services manually:

#### Environment Setup

1. **Set up environment variables**

```bash
# Copy the example environment file
cp .env.example .env

# Edit .env with your values
# REQUIRED: Set JWT_SECRET to a secure value (at least 32 characters)
JWT_SECRET=your-super-secret-jwt-key-here-at-least-32-characters-long
```

2. **Start services in order**

```bash
# 1. Start Eureka Server
cd Infrastructure/eureka-server
mvn spring-boot:run

# 2. Start Config Server
cd ../config-server
mvn spring-boot:run

# 3. Start API Gateway
cd ../api-gateway
mvn spring-boot:run

# 4. Start Microservices
cd ../../services/user-service
mvn spring-boot:run

cd ../restaurant-service
mvn spring-boot:run

cd ../order-service
mvn spring-boot:run
```

## 🔐 Security Configuration

- JWT-based authentication handled at API Gateway
- Environment variable configuration for sensitive data
- Circuit breaker patterns for service resilience
- H2 in-memory databases for development (configure production databases via environment variables)

## 📚 API Documentation

### Authentication

```http
# Sign up
POST http://localhost:8080/user-service/auth/signup
Content-Type: application/json
{
  "username": "user",
  "password": "password",
  "role": "ROLE_USER"
}

# Login
POST http://localhost:8080/user-service/auth/login
Content-Type: application/json
{
  "username": "user",
  "password": "password"
}
```

### Orders

```http
# Create order
POST http://localhost:8080/order-service/orders?userId=1&restaurantId=1&item=pizza&qty=2
```

## 🛠️ Development

### Running Tests

```bash
mvn test
```

### Building

```bash
mvn clean package
```

## 🔧 Configuration

### Production Deployment

- Set `JWT_SECRET` environment variable
- Configure production databases
- Update service discovery URLs
- Enable HTTPS and security headers

### Environment Variables

See `.env.example` for all available configuration options.

## 📋 Features

- ✅ Microservices architecture
- ✅ API Gateway with routing
- ✅ Service discovery with Eureka
- ✅ JWT authentication
- ✅ Circuit breaker patterns
- ✅ Centralized configuration
- ✅ Request validation
- ✅ Exception handling

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## ⚠️ Security Notice

This project includes example JWT secrets for development. **NEVER** use these in production. Always set secure environment variables for production deployments.
