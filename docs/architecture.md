# SmartEats — System Architecture

## High-Level Architecture

```mermaid
graph TB
    Client["Mobile / Web Client"]

    subgraph Gateway["API Gateway :8080"]
        GW[Spring Cloud Gateway<br/>Rate Limiting · Routing · Auth]
    end

    subgraph Services["Microservices"]
        US[user-service :8081<br/>Auth · Profiles]
        RS[restaurant-service :8082<br/>Menus · Listings]
        OS[order-service :8083<br/>Order Lifecycle]
        PS[payment-service :8084<br/>Payments]
        DS[driver-service :8085<br/>Assignment · Tracking]
        NS[notification-service :8086<br/>Email · SMS]
        AS[analytics-service :8087<br/>Reports]
    end

    subgraph Infra["Infrastructure"]
        MySQL[(MySQL 8<br/>Per-service DB)]
        Redis[(Redis<br/>Cache · Sessions)]
        Kafka[Apache Kafka<br/>Event Bus]
        Cassandra[(Cassandra<br/>Order History)]
        MinIO[MinIO<br/>File Storage]
    end

    subgraph Observability["Observability"]
        Prometheus[Prometheus]
        Grafana[Grafana]
        Kibana[Kibana · ELK]
    end

    Client --> GW
    GW --> US & RS & OS & PS & DS & AS

    US --> MySQL
    US --> Redis

    RS --> MySQL
    RS --> MinIO

    OS --> MySQL
    OS --> Cassandra
    OS --> Kafka

    PS --> MySQL
    PS --> Kafka

    DS --> MySQL
    DS --> Kafka

    NS --> Kafka

    Services --> Prometheus
    Prometheus --> Grafana
    Services --> Kibana
```

---

## Service Responsibilities

| Service | Responsibility | DB | Events |
|---|---|---|---|
| **user-service** | Registration, login, JWT auth, profiles | MySQL | — |
| **restaurant-service** | Restaurant CRUD, menus, images | MySQL + MinIO | — |
| **order-service** | Place order, track status, history | MySQL + Cassandra | Publishes `order.placed`, `order.cancelled` |
| **payment-service** | Process payment, refunds | MySQL | Consumes `order.placed`, publishes `payment.success` |
| **driver-service** | Driver assignment, GPS tracking | MySQL | Consumes `payment.success`, publishes `delivery.assigned` |
| **notification-service** | Email/SMS via Kafka | — | Consumes all events |
| **analytics-service** | Revenue, trends, reports | Cassandra | Consumes all events |
| **api-gateway** | Routing, rate limiting, auth filter | — | — |

---

## user-service Internal Architecture

```mermaid
graph LR
    HTTP[HTTP Request]

    subgraph FilterChain["Spring Security Filter Chain"]
        JwtFilter[JwtAuthenticationFilter]
        AuthFilter[ExceptionTranslationFilter]
    end

    subgraph Controller["Controller Layer"]
        UC[UserController]
    end

    subgraph Service["Service Layer"]
        US[UserService<br/>@Transactional]
    end

    subgraph Data["Data Layer"]
        UR[UserRepository<br/>JpaRepository]
        UM[UserMapper<br/>MapStruct]
    end

    subgraph DB["Persistence"]
        MySQL[(MySQL<br/>users table)]
        Flyway[Flyway<br/>V1, V2 migrations]
    end

    subgraph Security["Security"]
        JWT[JwtTokenProvider]
        UDS[UserDetailsServiceImpl]
        PWD[BCryptPasswordEncoder]
    end

    HTTP --> JwtFilter --> AuthFilter --> UC
    UC --> US
    US --> UR & UM
    UR --> MySQL
    Flyway --> MySQL
    UC --> JWT
    JWT --> UDS --> UR
    US --> PWD
```

---

## Request Flow — Login

```
POST /api/users/login
        │
        ▼
JwtAuthenticationFilter
  → no token present → passes through
        │
        ▼
UserController.login()
  → AuthenticationManager.authenticate(email, password)
        │
        ▼
DaoAuthenticationProvider
  → UserDetailsServiceImpl.loadUserByUsername(email)
  → fetches User from MySQL
  → BCrypt.matches(rawPassword, storedHash)
        │
   ┌────┴────┐
  FAIL      PASS
   │         │
  401       JwtTokenProvider.generateToken()
             → JWT signed with HS256
             → returned in ApiResponse<String>
```

---

## Request Flow — Protected Endpoint

```
GET /api/users/{id}
Authorization: Bearer <jwt>
        │
        ▼
JwtAuthenticationFilter
  → extract token from header
  → JwtTokenProvider.validateToken(token)
  → getEmailFromToken() → getRolesFromToken()
  → build UsernamePasswordAuthenticationToken
  → store in SecurityContextHolder
        │
        ▼
UserController.getById()
  → UserService.getById(id)
  → UserRepository.findByIdAndActiveTrue(id)
  → UserMapper.toResponse(user)
  → ApiResponse.success(userResponse)
        │
        ▼
200 OK { success: true, data: { id, name, email, role } }
```

---

## Data Model — user-service

```
users
┌─────────────┬──────────────┬──────────────────────────────┐
│ Column      │ Type         │ Notes                        │
├─────────────┼──────────────┼──────────────────────────────┤
│ id          │ BIGINT PK    │ Auto-increment               │
│ name        │ VARCHAR(100) │ NOT NULL                     │
│ email       │ VARCHAR(150) │ NOT NULL, UNIQUE, indexed    │
│ phone       │ VARCHAR(20)  │ NULL (added in V2 migration) │
│ password    │ VARCHAR(255) │ BCrypt hashed                │
│ role        │ VARCHAR(20)  │ CUSTOMER/RESTAURANT_OWNER/   │
│             │              │ DRIVER/ADMIN                 │
│ active      │ BOOLEAN      │ DEFAULT TRUE (soft delete)   │
│ created_at  │ DATETIME(6)  │ Auto-set on insert           │
│ updated_at  │ DATETIME(6)  │ Auto-set on update           │
└─────────────┴──────────────┴──────────────────────────────┘

Flyway migrations:
  V1__create_users_table.sql  → initial schema
  V2__add_phone_to_users.sql  → added phone column
```

---

## Security Architecture

```
JWT Token Structure:
┌──────────────┬─────────────────────────────┬───────────────┐
│   Header     │         Payload             │   Signature   │
│  alg: HS256  │  sub: email                 │  HMAC-SHA256  │
│  typ: JWT    │  roles: ROLE_CUSTOMER       │  (secret key) │
│              │  iat: issued timestamp      │               │
│              │  exp: expiry timestamp      │               │
└──────────────┴─────────────────────────────┴───────────────┘

Token lifetime: 24 hours (configurable via app.jwt.expiration-ms)
Algorithm: HS256 (symmetric — single secret key)
Storage: Client-side only (stateless server)
```

---

## Planned Event Architecture (Kafka)

```
order-service          payment-service        driver-service
      │                       │                      │
      │ order.placed ──────►  │                      │
      │                       │ payment.success ───► │
      │                       │                      │ delivery.assigned
      │                       │                      │       │
      └───────────────────────┴──────────────────────┘       │
                                                              ▼
                                                   notification-service
                                                   analytics-service
```

---

## Infrastructure Stack

| Component | Purpose | Port |
|---|---|---|
| MySQL 8 | Relational data per service | 3306 |
| Redis | Response caching, session store | 6379 |
| Apache Kafka | Async event bus between services | 9092 |
| Cassandra | Order history (write-heavy, time-series) | 9042 |
| MinIO | Restaurant images, documents | 9000 |
| Prometheus | Metrics scraping | 9090 |
| Grafana | Metrics dashboards | 3000 |
| Kibana | Log aggregation (ELK stack) | 5601 |
