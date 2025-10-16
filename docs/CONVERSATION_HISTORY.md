# Smart Delivery System - Conversation History

## Date: September 24-26, 2025

## Overview

This document contains the complete conversation history and troubleshooting session for the Smart Delivery System microservices project.

## Initial Problem

- JWT validation issue in API Gateway vs User Service
- Question: "So JWT is validated in api gateway, then validation of jwt in user service is not needed right and its filter?"

## Architecture Decisions Made

### 1. JWT Validation Strategy

- **Decision**: JWT validation only in API Gateway
- **Rationale**: Single point of authentication in microservices architecture
- **Implementation**:
  - API Gateway validates JWT tokens
  - User Service accepts pre-validated requests
  - Removed redundant JWT validation from microservices

### 2. Security Configuration

- **API Gateway**: Acts as security boundary
- **User Service**: Minimal security config (CSRF disabled, permit all requests)
- **Config Server**: Security disabled for development
- **Eureka Server**: Security disabled for service registration

## Technical Issues Resolved

### Issue 1: Config Server Authentication

**Problem**: Config server showing login page
**Root Cause**: Spring Security enabled by default
**Solution**:

```yaml
spring:
  security:
    enabled: false
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
      - org.springframework.boot.actuate.autoconfigure.security.servlet.ManagementWebSecurityAutoConfiguration
```

### Issue 2: User Service Config Reading

**Problem**: User service unable to read from config server
**Error**: `Could not extract response: no suitable HttpMessageConverter found`
**Solution**: Disabled security on config server

### Issue 3: Eureka Server Authentication

**Problem**: Eureka dashboard requiring login
**Solution**: Added security exclusions to eureka-server application.yml

### Issue 4: API Gateway Routing (404 Errors)

**Problem**: `POST http://localhost:8080/user-service/auth/signup` returning 404
**Root Cause**: Service discovery routing issues
**Investigation**:

- Service registered as "USER-SERVICE" in Eureka
- Gateway configured with `lower-case-service-id: true`
- VIP address showed as "user-service"

**Solutions Attempted**:

1. Explicit routes with `lb://USER-SERVICE`
2. StripPrefix filter to remove `/user-service` from path
3. Discovery locator configuration

### Issue 5: API Gateway Security (401/403 Errors)

**Problem**: API Gateway blocking requests with security
**Root Cause**: SecurityConfig enabling WebFlux security
**Solution**: Modified SecurityConfig to permit all requests:

```java
@Bean
public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
    return http
        .csrf(csrf -> csrf.disable())
        .authorizeExchange(ex -> ex
            .anyExchange().permitAll()
        )
        .build();
}
```

### Issue 6: CSRF Token Errors

**Problem**: "An expected CSRF token cannot be found"
**Root Cause**: @Profile("dev") on SecurityConfig causing fallback to default security
**Solution**: Removed @Profile annotation

### Issue 7: Connection Reset (500 Errors)

**Problem**: `java.net.SocketException: Connection reset`
**Root Cause**: User service AuthController depends on JwtUtil but JWT dependencies removed
**Current Status**: Investigating - need to either:

- Add JWT dependencies back to user service, OR
- Remove JwtUtil dependency from AuthController

## File Changes Made

### 1. Security Configurations

- `Infrastructure/config-server/src/main/resources/application.yml`
- `Infrastructure/eureka-server/src/main/resources/application.yml`
- `Infrastructure/api-gateway/src/main/java/com/systemdesign/SecurityConfig.java`
- `services/user-service/src/main/java/com/systemdesign/SecurityConfig.java`

### 2. API Gateway Configuration

- `Infrastructure/api-gateway/src/main/resources/application.yml`
- `Infrastructure/config-server/src/main/resources/config-repo/api-gateway.yml`

### 3. Service Dependencies

- Removed JWT filters from user service
- Removed JwtAuthenticationFilter.java and JwtUtil.java from user service
- Added/removed JWT dependencies from user service pom.xml (multiple times)

## Current System Architecture

```
Client → API Gateway (8080) → [JWT Validation] → User Service (8081) → [No Auth Check]
                           → [Route Discovery] → Restaurant Service (8082)
         ↓
     Eureka Server (8761)
         ↑
   Config Server (8888)
```

## Service Ports

- API Gateway: 8080
- User Service: 8081
- Restaurant Service: 8082 (planned)
- Eureka Server: 8761
- Config Server: 8888

## Current Status

- **API Gateway**: Configured for routing with security disabled
- **User Service**: Security minimal, but AuthController has JwtUtil dependency issue
- **Config Server**: Working without authentication
- **Eureka Server**: Working without authentication
- **Service Discovery**: Services registering properly with Eureka

## Next Steps Required

1. Fix AuthController JwtUtil dependency in user service
2. Test complete flow: signup → login → protected resource access
3. Implement restaurant service with similar patterns
4. Add proper error handling and logging

## Key Learnings

1. Microservices security should be centralized at API Gateway
2. Service discovery configuration requires careful attention to naming conventions
3. Spring Security auto-configuration can be tricky - exclusions must be comprehensive
4. Profile-based configuration can cause unexpected fallbacks

## Configuration Files State

### API Gateway Routes (Final)

```yaml
spring:
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
          lower-case-service-id: true
      routes:
        - id: user-service-route
          uri: lb://USER-SERVICE
          predicates:
            - Path=/user-service/**
          filters:
            - StripPrefix=1
```

### Security Exclusions Pattern

```yaml
spring:
  security:
    enabled: false
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.security.[servlet|reactive].SecurityAutoConfiguration
      - org.springframework.boot.actuate.autoconfigure.security.[servlet|reactive].ManagementWebSecurityAutoConfiguration
```

## Test Requests Used

```http
# Signup through API Gateway
POST http://localhost:8080/user-service/auth/signup
Content-Type: application/json
{
  "username": "jack",
  "password": "1234",
  "role": "ROLE_USER"
}

# Direct signup to user service
POST http://localhost:8081/auth/signup
Content-Type: application/json
{
  "username": "directtest",
  "password": "1234",
  "role": "ROLE_USER"
}

# Eureka service check
GET http://localhost:8761/eureka/apps

# Config server check
GET http://localhost:8888/user-service/default
```

## Dependencies Management

- JWT libraries managed in parent POM
- Services include only needed dependencies
- Config client included where needed
- Eureka client included in all services

---

_This conversation history documents the complete troubleshooting and configuration process for the Smart Delivery System microservices architecture._
