# SmartEats 🍔

A production-grade food delivery platform built as a **Maven multi-module microservices architecture** using Java 17 and Spring Boot 3.

> **Status:** In active development — user-service complete, remaining services in progress.

---

## Architecture Overview

```
                        ┌─────────────────┐
                        │   API Gateway   │  :8080
                        │  (Spring Cloud) │
                        └────────┬────────┘
                                 │
          ┌──────────────────────┼──────────────────────┐
          │                      │                      │
   ┌──────▼──────┐       ┌───────▼──────┐      ┌───────▼──────┐
   │ user-service│       │  restaurant  │      │order-service │
   │   :8081     │       │  service     │      │   :8083      │
   └──────┬──────┘       │   :8082      │      └───────┬──────┘
          │              └──────────────┘              │
          │                                            │
   ┌──────▼──────┐                            ┌────────▼─────┐
   │    MySQL    │                            │payment-service│
   │  (users)   │                            │    :8084      │
   └─────────────┘                            └──────────────┘
          │
   ┌──────▼──────┐       ┌──────────────┐      ┌─────────────┐
   │    Redis    │       │    Kafka     │      │  Cassandra  │
   │  (cache)   │       │   (events)   │      │  (history)  │
   └─────────────┘       └──────────────┘      └─────────────┘
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Build | Maven multi-module |
| Database | MySQL 8 |
| Migrations | Flyway |
| ORM | Spring Data JPA + Hibernate |
| Mapping | MapStruct |
| Security | Spring Security + JWT (JJWT) |
| Caching | Redis *(planned)* |
| Messaging | Apache Kafka *(planned)* |
| Storage | MinIO *(planned)* |
| Gateway | Spring Cloud Gateway *(planned)* |
| Containers | Docker + Docker Compose *(planned)* |
| Orchestration | Kubernetes + Helm *(planned)* |
| CI/CD | GitHub Actions *(planned)* |
| Observability | Prometheus + Grafana + Kibana *(planned)* |

---

## Module Structure

```
SmartEats/
├── smarteats-commons/        # Shared DTOs, exceptions, response wrappers
├── user-service/             # Authentication, user management (COMPLETE)
├── restaurant-service/       # Restaurant & menu management
├── order-service/            # Order lifecycle management
├── payment-service/          # Payment processing
├── driver-service/           # Driver assignment & tracking
├── notification-service/     # Email/SMS notifications
├── analytics-service/        # Reporting & analytics
└── api-gateway/              # Single entry point, routing
```

---

## Services

### user-service (Complete)
Handles user registration, authentication, and profile management.

**Key endpoints:**

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/users/register` | Register new user | Public |
| POST | `/api/users/login` | Login, returns JWT | Public |
| GET | `/api/users/{id}` | Get user by ID | Required |
| GET | `/api/users/by-email` | Get user by email | Required |
| GET | `/api/users/customers` | Paginated customer list | Required |
| PATCH | `/api/users/{id}` | Update user | Required |
| DELETE | `/api/users/{id}` | Deactivate user | Required |

**What's built:**
- JWT stateless authentication (HS256)
- BCrypt password hashing
- Role-based access control (CUSTOMER, RESTAURANT_OWNER, DRIVER, ADMIN)
- Bean Validation on all request DTOs
- Flyway schema versioning (V1: users table, V2: phone column)
- Paginated queries with configurable page size limits
- Uniform `ApiResponse<T>` wrapper on all responses
- Global exception handling (404, 409, 400, 500)

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+
- Docker *(optional, for infrastructure)*

### 1. Clone the repo
```bash
git clone git@github.com:ayusha338/SmartEats.git
cd SmartEats
```

### 2. Set up MySQL
```sql
CREATE DATABASE smarteats_users;
CREATE USER 'smarteats'@'localhost' IDENTIFIED BY 'smarteats123';
GRANT ALL PRIVILEGES ON smarteats_users.* TO 'smarteats'@'localhost';
```

### 3. Configure the dev profile
Edit `user-service/src/main/resources/application-dev.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smarteats_users
    username: smarteats
    password: smarteats123
```

### 4. Build and run
```bash
# Build commons first
mvn clean install -pl smarteats-commons

# Run user-service
cd user-service
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 5. Test the API
```bash
# Register
curl -X POST http://localhost:8081/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Ayush","email":"ayush@test.com","password":"password123"}'

# Login
curl -X POST http://localhost:8081/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ayush@test.com","password":"password123"}'
```

---

## Project Conventions

- **Response format:** All endpoints return `ApiResponse<T>` — `{ success, message, data, statusCode }`
- **Pagination:** All list endpoints accept `?page=0&size=20`, capped at `maxPageSize`
- **Migrations:** Never edit applied Flyway migrations — add new versioned files only
- **Security:** JWT in `Authorization: Bearer <token>` header for protected endpoints
- **Profiles:** `dev` for local development, `prod` for production

---

## Roadmap

- [x] Project setup (Maven multi-module, Git Flow)
- [x] Commons library (ApiResponse, exceptions, GlobalExceptionHandler)
- [x] user-service (JPA, REST, JWT security, Flyway)
- [ ] Redis caching layer
- [ ] restaurant-service
- [ ] order-service + Kafka events
- [ ] payment-service
- [ ] driver-service
- [ ] notification-service (Kafka consumer)
- [ ] API Gateway
- [ ] Docker Compose for full stack
- [ ] Kubernetes + Helm deployment
- [ ] GitHub Actions CI/CD pipeline
- [ ] Observability (Prometheus, Grafana, Kibana)

---

## License

MIT
