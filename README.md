# Online-shopping Microservices Platform

A full-stack online-shopping platform built with microservices architecture, featuring a modern React frontend and Spring Boot backend services.

## Final version code can be seen in Final_Version_with_md_file branch.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen)
![React](https://img.shields.io/badge/React-18.2.0-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Microservices](#microservices)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [User Context System](#user-context-system)
- [Testing](#testing)
- [Project Structure](#project-structure)

## 🎯 Overview

This project implements a scalable e-commerce platform using microservices architecture. Each service is independently deployable, uses its own database, and communicates via REST APIs and Kafka messaging.

### Key Features

- **Microservices Architecture**: Independent, scalable services
- **JWT Authentication**: Secure user authentication via API Gateway
- **Service Discovery**: Eureka for dynamic service registration
- **Event-Driven**: Kafka for asynchronous communication
- **Multi-Database**: MySQL, PostgreSQL, MongoDB, and Cassandra
- **Modern Frontend**: React with TypeScript, Ant Design, and TailwindCSS
- **API Gateway**: Centralized routing with JWT validation
- **User Context Propagation**: Automatic user information sharing across services
- **Docker Support**: Containerized deployment with Docker Compose

## 🏗 Architecture

```
┌─────────────┐
│   Frontend  │ (React + TypeScript)
└──────┬──────┘
       │ HTTP/REST
┌──────▼──────────────────────────────────────────┐
│            API Gateway (Port 8080)              │
│         (JWT Authentication & Routing)          │
└──────┬──────────────────────────────────────────┘
       │
┌──────▼────────────────────────────────────────────┐
│         Service Registry (Eureka - 8761)          │
└───────────────────────────────────────────────────┘
       │
┌──────┴──────┬──────────┬──────────┬─────────┬──────────┐
│             │          │          │         │          │
▼             ▼          ▼          ▼         ▼          ▼
Account    Item     Order     Payment   Cart   Notification
Service   Service  Service   Service  Service   Service
(8081)    (8082)   (8083)    (8084)
MySQL    MongoDB  Cassandra PostgreSQL

                    ┌─────────┐
                    │  Kafka  │
                    └─────────┘
```

## 🛠 Tech Stack

### Backend
- **Java 17**
- **Spring Boot 3.1.5**
- **Spring Cloud 2022.0.4**
- **Spring Security** with JWT
- **Netflix Eureka** (Service Discovery)
- **Apache Kafka** (Message Broker)
- **Swagger/OpenAPI** (API Documentation)

### Frontend
- **React 18.2**
- **TypeScript**
- **Vite** (Build Tool)
- **Ant Design** (UI Components)
- **TailwindCSS** (Styling)
- **React Router** (Routing)
- **React Query** (Data Fetching)
- **Zustand** (State Management)

### Databases
- **MySQL 8.0** - Account Service
- **PostgreSQL 15** - Payment Service
- **MongoDB 6.0** - Item Service
- **Cassandra 4.1** - Order Service

### DevOps
- **Docker & Docker Compose**
- **JMeter** (Load Testing)
- **JaCoCo** (Code Coverage)
- **Postman** (API Testing)

## 🔧 Microservices

### 1. API Gateway (Port 8080)
- Routes requests to appropriate microservices
- JWT authentication and validation
- Request/response filtering
- Aggregated Swagger documentation

### 2. Service Registry (Port 8761)
- Eureka server for service discovery
- Health monitoring
- Load balancing support

### 3. Account Service (Port 8081)
- User registration and authentication
- JWT token generation
- User profile management
- **Database**: MySQL

### 4. Item Service (Port 8082)
- Product catalog management
- Inventory tracking
- Search and filtering
- **Database**: MongoDB

### 5. Order Service (Port 8083)
- Order creation and management
- Order status tracking
- Integration with payment and item services
- **Database**: Cassandra

### 6. Payment Service (Port 8084)
- Payment processing
- Payment method management
- Transaction history
- **Database**: PostgreSQL

### 7. Cart Service
- Shopping cart management
- Add/remove items
- Cart persistence

### 8. Notification Service
- Email notifications
- Order status updates
- Event-driven notifications via Kafka

### 9. Common Module
- Shared utilities and DTOs
- UserContext for cross-service user propagation
- Common configurations

## 📦 Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **Node.js 18+** and npm
- **Docker** and **Docker Compose**
- **Git**

## 🚀 Getting Started

### Option 1: Docker Compose (Recommended)

1. **Clone the repository**
```bash
git clone <repository-url>
cd ecommerce-microservices
```

2. **Build and start all services**
```bash
docker-compose up -d
```

3. **Access the services**
- Frontend: `http://localhost:3000`
- API Gateway: `http://localhost:8080`
- Eureka Dashboard: `http://localhost:8761`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option 2: Local Development

1. **Start infrastructure services**
```bash
docker-compose up -d mysql postgres mongodb cassandra kafka zookeeper
```

2. **Build all services**
```bash
mvn clean install
```

3. **Start services in order:**

```bash
# 1. Service Registry
cd service-registry
mvn spring-boot:run

# 2. Microservices (in separate terminals)
cd account-service && mvn spring-boot:run
cd item-service && mvn spring-boot:run
cd order-service && mvn spring-boot:run
cd payment-service && mvn spring-boot:run
cd cart-service && mvn spring-boot:run
cd Notification-Service && mvn spring-boot:run

# 3. API Gateway
cd api-gateway && mvn spring-boot:run
```

4. **Start Frontend**
```bash
cd ecommerce-frontend
npm install
npm run dev
```

### Service Startup Order

1. Infrastructure (Databases, Kafka)
2. Service Registry (Eureka)
3. Backend Microservices
4. API Gateway
5. Frontend

## 📚 API Documentation

### Accessing Swagger UI

Navigate to: `http://localhost:8080/swagger-ui.html`

The API Gateway provides aggregated Swagger documentation for all services.

### Authentication

1. **Login**: `POST /api/auth/login`
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

2. **Get JWT token** from response

3. **Authorize in Swagger**: Click "Authorize" button and enter token:
```
Bearer <your-jwt-token>
```

4. All subsequent requests will include the JWT token

### Available Service Docs
- Account Service API
- Payment Service API
- Item Service API
- Order Service API
- Cart Service API

Select different services from the top-right dropdown in Swagger UI.

## 🔐 User Context System

The platform uses a custom `UserContext` system to propagate user information across microservices without passing it explicitly in every request.

### How It Works

#### Step 1: User Login & JWT Generation

1. Frontend sends login request to API Gateway (`/api/auth/login`)
2. Gateway forwards to Account Service
3. Account Service validates credentials and generates JWT
4. JWT contains: `userId`, `username`, `email`, `role`
5. JWT returned to frontend (stored in localStorage)

#### Step 2: JWT to UserContext Flow

```
User Request (with JWT)
        ↓
API Gateway (JwtAuthenticationFilter)
        ↓ (validates JWT, extracts user info)
        ↓ (adds X-User-* headers)
        ↓
Downstream Service
        ↓
UserContextInterceptor
        ↓ (reads headers, stores in ThreadLocal)
        ↓
Controller/Service
        ↓
UserContext.getUserId() ✅
```

#### Step 3: Cross-Service Communication

When one service calls another, configure `RestTemplate` to propagate user context:

```java
@Configuration
public class RestTemplateConfig {
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(Collections.singletonList(
            (request, body, execution) -> {
                UserContext.UserInfo userInfo = UserContext.get();
                if (userInfo != null) {
                    request.getHeaders().add("X-User-Id", String.valueOf(userInfo.getUserId()));
                    request.getHeaders().add("X-User-Username", userInfo.getUsername());
                    request.getHeaders().add("X-User-Email", userInfo.getEmail());
                    request.getHeaders().add("X-User-Role", userInfo.getRole());
                }
                return execution.execute(request, body);
            }
        ));
        return restTemplate;
    }
}
```

### Using UserContext in Controllers

```java
@GetMapping("/my-orders")
public List<Order> getMyOrders() {
    Long userId = UserContext.getUserId();
    return orderService.findByUserId(userId);
}
```

No need to pass userId as parameter - it's automatically available via ThreadLocal!

## 🧪 Testing

### Unit Tests
```bash
mvn test
```

### Code Coverage (JaCoCo)
```bash
mvn clean test jacoco:report
```
Coverage reports: `target/site/jacoco/index.html`

### Load Testing (JMeter)
```bash
# Item Service load test
jmeter -n -t ItemService-LoadTest.jmx -l results.jtl -e -o report
```

See `JMETER_TEST_README.md` for detailed load testing documentation.

### Postman Collection
Import `Ecommerce-API.postman_collection.json` into Postman for API testing.

### PowerShell Test Scripts
```powershell
# Test item service
./test-item-service.ps1

# Test with authentication
./test-item-authenticated.ps1

# Complete test suite
./test-item-complete.ps1
```

## 📁 Project Structure

```
ecommerce-microservices/
├── account-service/          # User authentication & management
├── api-gateway/              # API Gateway with JWT auth
├── cart-service/             # Shopping cart management
├── common/                   # Shared utilities & UserContext
├── item-service/             # Product catalog
├── Notification-Service/     # Notification handling
├── order-service/            # Order management
├── payment-service/          # Payment processing
├── service-registry/         # Eureka server
├── ecommerce-frontend/       # React frontend
├── init-scripts/             # Database initialization
├── docker-compose.yml        # Docker orchestration
├── pom.xml                   # Root Maven configuration
├── Ecommerce-API.postman_collection.json
├── ItemService-LoadTest.jmx
└── README.md
```

## 📊 Performance & Optimization

See detailed performance testing results:
- `TEST-RESULTS.md` - Initial test results
- `OPTIMIZATION-TEST-REPORT.md` - Optimization analysis
- `FINAL_TEST_RESULTS.md` - Final performance metrics

## 📖 Additional Documentation

- `ACCOUNT-AND-API-GATEWAY-ANALYSIS.md` - Account service & Gateway analysis (Chinese)
- `ACCOUNT-AND-API-GATEWAY-ANALYSIS-EN.md` - Account service & Gateway analysis (English)
- `FRONTEND-SCOPE.md` - Frontend development scope
- `FRONTEND_SUMMARY.md` - Frontend implementation summary
- `快速开始.md` - Quick start guide (Chinese)

## 🌐 Service Ports

| Service | Port | Database |
|---------|------|----------|
| Frontend | 3000 | - |
| API Gateway | 8080 | - |
| Service Registry | 8761 | - |
| Account Service | 8081 | MySQL (3306) |
| Item Service | 8082 | MongoDB (27017) |
| Order Service | 8083 | Cassandra (9042) |
| Payment Service | 8084 | PostgreSQL (5432) |
| Kafka | 9092 | - |
| Zookeeper | 2181 | - |

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License.

## 👥 Team

Developed as a Final Project for Fullstack Development Course.

## 📞 Support

For questions or issues, please open an issue in the repository.

---

**Happy Coding! 🚀**


