# Finance Dashboard Backend

A robust, production-grade Spring Boot backend for financial data processing and access control. This system enables secure management of financial records — income and expense transactions — with comprehensive role-based access control, JWT authentication, and financial analytics.

---

## Table of Contents

1. [Tech Stack](#tech-stack)
2. [Project Structure](#project-structure)
3. [Getting Started](#getting-started)
4. [Configuration](#configuration)
5. [Authentication & Security](#authentication--security)
6. [API Endpoints](#api-endpoints)
7. [Database Schema](#database-schema)
8. [Error Handling](#error-handling)
9. [Business Logic Overview](#business-logic-overview)
10. [Dependencies](#dependencies)
11. [Development Guide](#development-guide)
12. [Troubleshooting](#troubleshooting)

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Programming language |
| Spring Boot | 3.2.4 | Application framework |
| Spring Security | 3.2.4 | Authentication and authorization |
| JWT (JJWT) | 0.12.5 | Token-based authentication |
| MySQL | 8.0+ | Relational database |
| Spring Data JPA | 3.2.4 | ORM and data access |
| Flyway | 10.0+ | Database migration management |
| Lombok | 1.18+ | Boilerplate code reduction |
| Spring Boot DevTools | 3.2.4 | Auto-restart during development |

---

## Project Structure

```
src/main/java/com/zorvyn/finance/
├── FinanceBackendApplication.java          → Application entry point
│
├── config/
│   └── SecurityConfig.java                → JWT filter chain, role rules, CORS
│
├── constant/
│   └── ErrorCodeEnum.java                 → All error codes FIN-001 to FIN-999
│
├── controller/
│   ├── AuthController.java                → POST /api/auth/login
│   ├── UserController.java                → User CRUD (ADMIN only)
│   ├── FinancialRecordController.java     → Record CRUD with filtering
│   └── DashboardController.java           → Financial analytics
│
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── UpdateUserRequest.java
│   │   └── FinancialRecordRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── FinancialRecordResponse.java
│       ├── DashboardResponse.java
│       └── ErrorResponse.java
│
├── exception/
│   ├── FinanceException.java              → Single custom exception with error code + HTTP status
│   └── GlobalExceptionHandler.java        → Centralized exception to JSON error mapping
│
├── model/
│   ├── User.java                          → users table entity
│   ├── FinancialRecord.java               → financial_records table entity
│   ├── Role.java                          → Enum: VIEWER, ANALYST, ADMIN
│   └── TransactionType.java               → Enum: INCOME, EXPENSE
│
├── repository/
│   ├── UserRepository.java                → JPA CRUD for User
│   ├── FinancialRecordRepository.java     → JPA + custom query fragment
│   └── custom/
│       ├── FinancialRecordCustomRepository.java      → Interface for complex queries
│       └── FinancialRecordCustomRepositoryImpl.java  → EntityManager implementation
│
├── security/
│   ├── JwtAuthFilter.java                 → Validates JWT on every request
│   ├── JwtUtils.java                      → Token generation and parsing
│   └── UserDetailsServiceImpl.java        → Loads user from DB for Spring Security
│
└── service/
    ├── AuthService.java / impl            → Login, token generation
    ├── UserService.java / impl            → User management
    ├── FinancialRecordService.java / impl → Record CRUD and filtering
    └── DashboardService.java / impl       → Financial analytics aggregation

src/main/resources/
├── application.properties                 → Common config, default profile = local
├── application-local.properties           → Local developer machine
├── application-dev.properties             → Shared development server
├── application-qa.properties              → QA testing environment
├── application-uat.properties             → User acceptance testing
├── application-prod.properties            → Production (uses environment variables)
└── db/migration/
    ├── V1__create_users_table.sql
    ├── V2__create_financial_records_table.sql
    └── V3__insert_default_admin.sql
```

---

## Getting Started

### Prerequisites

- Java 17+ — [Download](https://www.oracle.com/java/technologies/downloads/#java17)
- Maven 3.8+ — [Download](https://maven.apache.org/)
- MySQL 8.0+ — [Download](https://www.mysql.com/)
- Postman (for API testing)

### Step 1 — Clone the Repository

```bash
git clone <repository-url>
cd finance-backend
```

### Step 2 — Create the Database

```sql
CREATE DATABASE finance_db_local;
```

Or the application will create it automatically if `createDatabaseIfNotExist=true` is present in the URL.

### Step 3 — Configure Database Credentials

Edit `src/main/resources/application-local.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_db_local?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### Step 4 — Build the Project

```bash
mvn clean install
```

### Step 5 — Run the Application

```bash
mvn spring-boot:run
```

You should see this in the console:

```
INFO - Started FinanceBackendApplication in 5.x seconds
```

Flyway will automatically create all tables and seed the default admin.

### Step 6 — Default Admin Credentials

A default ADMIN account is created by Flyway migration `V3`:

```
Email:    admin@zorvyn.io
Password: Admin@123
Role:     ADMIN
```

> **Important:** Change this password before deploying to any shared environment.

---

## Configuration

### Environment Profiles

The default profile is `local`. Switch profiles using:

```bash
# Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# JAR
java -jar finance-backend.jar --spring.profiles.active=prod

# Environment variable (CI/CD)
export SPRING_PROFILES_ACTIVE=prod
```

| Profile | Use Case | SQL Logging | Log Level | Pool Size |
|---|---|---|---|---|
| `local` | Developer machine | Enabled | DEBUG | Default |
| `dev` | Shared dev server | Enabled | DEBUG | 5 |
| `qa` | QA testing | Disabled | INFO | 5 |
| `uat` | User acceptance | Disabled | WARN | 10 |
| `prod` | Production | Disabled | ERROR | 20 |

### Production Environment Variables

In production, never hardcode credentials. Use environment variables:

```bash
export DB_URL=jdbc:mysql://prod-server:3306/finance_db
export DB_USERNAME=finance_user
export DB_PASSWORD=strong_password
export JWT_SECRET=your_256_bit_secret_key
```

These map to `application-prod.properties`:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
app.jwt.secret=${JWT_SECRET}
```

---

## Authentication & Security

### Authentication Flow

```
1. Admin creates a user account
   POST /api/users  (ADMIN token required)

2. User logs in
   POST /api/auth/login  →  receives JWT token

3. User includes token in every subsequent request
   Authorization: Bearer <token>

4. JwtAuthFilter validates token on every request
   Valid   → request proceeds
   Invalid → 401 Unauthorized
   No role → 403 Forbidden
```

### JWT Token Details

| Property | Value |
|---|---|
| Type | Bearer token |
| Algorithm | HS256 |
| Expiry | 24 hours (configurable) |
| Header | `Authorization: Bearer <token>` |

### Role-Based Access Control

| Action | VIEWER | ANALYST | ADMIN |
|---|---|---|---|
| Login | ✅ | ✅ | ✅ |
| View records | ✅ | ✅ | ✅ |
| View dashboard | ✅ | ✅ | ✅ |
| Create record | ❌ | ❌ | ✅ |
| Update record | ❌ | ❌ | ✅ |
| Delete record | ❌ | ❌ | ✅ |
| Manage users | ❌ | ❌ | ✅ |

> **Design decision:** Role is assigned at user creation and is intentionally immutable. Allowing role changes would enable privilege escalation attacks.

### Security Features

- BCrypt password hashing (strength 10)
- JWT validation on every protected request
- Stateless sessions — no server-side session storage
- Role enforcement at both URL level (`SecurityConfig`) and method level (`@PreAuthorize`)
- Soft delete for both users and records — data preserved for audit trail
- SQL injection prevention via JPA parameterized queries
- Generic error messages to prevent information leakage

---

## API Endpoints

### Authentication

#### `POST /api/auth/login`

Authenticate and receive a JWT token. No authorization header required.

**Request Body:**
```json
{
  "email": "admin@zorvyn.io",
  "password": "Admin@123"
}
```

**Response `200 OK`:**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "email": "admin@zorvyn.io",
    "fullName": "System Admin",
    "role": "ADMIN",
    "active": true,
    "createdAt": "2026-04-06T10:30:00"
  }
}
```

---

### User Management — ADMIN Only

All endpoints require `Authorization: Bearer <token>` with ADMIN role.

#### `POST /api/users` — Create User

**Request Body:**
```json
{
  "fullName": "Jane Smith",
  "email": "jane@zorvyn.io",
  "password": "secure123",
  "role": "ANALYST"
}
```

**Response `201 Created`:**
```json
{
  "id": 2,
  "email": "jane@zorvyn.io",
  "fullName": "Jane Smith",
  "role": "ANALYST",
  "active": true,
  "createdAt": "2026-04-06T10:30:00"
}
```

#### `GET /api/users` — List All Users

**Response `200 OK`:** Array of user objects.

#### `GET /api/users/{id}` — Get User by ID

**Response `200 OK`:** Single user object.

#### `PUT /api/users/{id}` — Update User

Only `fullName` and `active` are updatable. Role is immutable.

**Request Body:**
```json
{
  "fullName": "Jane Doe",
  "active": false
}
```

**Response `200 OK`:** Updated user object.

#### `DELETE /api/users/{id}` — Deactivate User

Soft delete — marks user as `active = false`. Record is preserved.

**Response `200 OK`:**
```json
{
  "message": "User deactivated successfully"
}
```

---

### Financial Records

#### `POST /api/records` — Create Record *(ADMIN only)*

**Request Body:**
```json
{
  "amount": 50000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "April salary"
}
```

**Response `201 Created`:**
```json
{
  "id": 1,
  "amount": 50000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "April salary",
  "createdByName": "System Admin",
  "createdAt": "2026-04-06T10:30:00",
  "updatedAt": "2026-04-06T10:30:00"
}
```

#### `GET /api/records` — List Records *(VIEWER and above)*

Supports filtering and pagination via query parameters.

| Parameter | Type | Example | Description |
|---|---|---|---|
| `type` | String | `INCOME` | Filter by transaction type |
| `category` | String | `Salary` | Filter by category |
| `from` | Date | `2026-01-01` | Filter from date (inclusive) |
| `to` | Date | `2026-04-30` | Filter to date (inclusive) |
| `page` | Integer | `0` | Page number (0-indexed) |
| `size` | Integer | `10` | Page size |

All parameters are optional and combinable:
```
GET /api/records?type=EXPENSE&category=Rent&from=2026-01-01&page=0&size=10
```

**Response `200 OK`:**
```json
{
  "content": [...],
  "totalElements": 42,
  "totalPages": 5,
  "number": 0,
  "size": 10
}
```

#### `GET /api/records/{id}` — Get Record *(VIEWER and above)*

**Response `200 OK`:** Single record object.

#### `PUT /api/records/{id}` — Update Record *(ADMIN only)*

**Request Body:** Same as create. All fields required.

**Response `200 OK`:** Updated record object.

#### `DELETE /api/records/{id}` — Delete Record *(ADMIN only)*

Soft delete — marks `deleted = true`. Record preserved for audit.

**Response `200 OK`:**
```json
{
  "message": "Record deleted successfully"
}
```

---

### Dashboard — VIEWER and Above

#### `GET /api/dashboard/summary`

Returns complete financial analytics.

**Response `200 OK`:**
```json
{
  "totalIncome": 85000.00,
  "totalExpenses": 42000.00,
  "netBalance": 43000.00,
  "incomeByCategory": {
    "Salary": 60000.00,
    "Freelance": 25000.00
  },
  "expenseByCategory": {
    "Rent": 20000.00,
    "Utilities": 5000.00,
    "Food": 17000.00
  },
  "monthlyTrends": [
    {
      "month": "2026-03",
      "income": 15000.00,
      "expense": 8000.00,
      "net": 7000.00
    },
    {
      "month": "2026-04",
      "income": 20000.00,
      "expense": 9000.00,
      "net": 11000.00
    }
  ],
  "recentActivity": [
    {
      "id": 5,
      "amount": 5000.00,
      "type": "EXPENSE",
      "category": "Rent",
      "date": "2026-04-01",
      "createdByName": "System Admin",
      "createdAt": "2026-04-06T09:00:00"
    }
  ]
}
```

---

## Database Schema

### `users` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `full_name` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(100) | NOT NULL, UNIQUE |
| `password` | VARCHAR(255) | NOT NULL (BCrypt hashed) |
| `role` | ENUM | NOT NULL — VIEWER, ANALYST, ADMIN |
| `active` | TINYINT(1) | NOT NULL, DEFAULT 1 |
| `created_at` | DATETIME | NOT NULL |
| `updated_at` | DATETIME | — |

### `financial_records` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `amount` | DECIMAL(15,2) | NOT NULL |
| `type` | ENUM | NOT NULL — INCOME, EXPENSE |
| `category` | VARCHAR(100) | NOT NULL |
| `date` | DATE | NOT NULL |
| `notes` | VARCHAR(500) | Nullable |
| `deleted` | TINYINT(1) | NOT NULL, DEFAULT 0 |
| `created_by` | BIGINT | NOT NULL, FK → users.id |
| `created_at` | DATETIME | NOT NULL |
| `updated_at` | DATETIME | — |

**Indexes:** `type`, `category`, `date`, `deleted` — for fast filtering.

### Entity Relationship

```
users (1) ──────────── (many) financial_records
  id ◄──────────────────── created_by (FK)
```

### Database Migrations (Flyway)

Migrations run automatically on startup in order:

| File | Description |
|---|---|
| `V1__create_users_table.sql` | Creates the users table |
| `V2__create_financial_records_table.sql` | Creates financial_records table with indexes |
| `V3__insert_default_admin.sql` | Seeds default admin account |

> **Rule:** Never edit an already-executed migration file. Always create a new `V{n}__description.sql` for changes.

---

## Error Handling

### Error Response Format

Every error — validation, business logic, or server — returns the same consistent shape:

```json
{
  "errorCode": "FIN-005",
  "errorMessage": "email must be a valid email address"
}
```

### How It Works

```
Request with invalid field
        ↓
@NotBlank(message = "EMAIL_BLANK") triggers
        ↓
GlobalExceptionHandler catches MethodArgumentNotValidException
        ↓
ErrorCodeEnum.valueOf("EMAIL_BLANK") → looks up error code + message
        ↓
Returns ErrorResponse { errorCode, errorMessage }
```

### Complete Error Code Reference

| Code | HTTP | Message | Trigger |
|---|---|---|---|
| FIN-001 | 400 | fullName must not be blank | Missing name |
| FIN-002 | 400 | fullName must be at least 2 characters | Name too short |
| FIN-003 | 400 | fullName must not exceed 100 characters | Name too long |
| FIN-004 | 400 | email must not be blank | Missing email |
| FIN-005 | 400 | email must be a valid email address | Invalid email format |
| FIN-006 | 400 | password must not be blank | Missing password |
| FIN-007 | 400 | password must be at least 6 characters | Password too short |
| FIN-008 | 400 | role must not be null (VIEWER, ANALYST, ADMIN) | Missing role |
| FIN-009 | 400 | role must be one of: VIEWER, ANALYST, ADMIN | Invalid role value |
| FIN-010 | 400 | active must be true or false | Invalid boolean |
| FIN-011 | 400 | amount must not be null | Missing amount |
| FIN-012 | 400 | amount must be greater than zero | Zero or negative |
| FIN-013 | 400 | amount format is invalid (max 13 digits, 2 decimals) | Precision exceeded |
| FIN-014 | 400 | type must not be null (INCOME or EXPENSE) | Missing type |
| FIN-015 | 400 | type must be one of: INCOME, EXPENSE | Invalid type value |
| FIN-016 | 400 | category must not be blank | Missing category |
| FIN-017 | 400 | category must not exceed 100 characters | Category too long |
| FIN-018 | 400 | date must not be null (format: yyyy-MM-dd) | Missing date |
| FIN-019 | 400 | notes must not exceed 500 characters | Notes too long |
| FIN-020 | 401 | Invalid email or password | Wrong credentials |
| FIN-021 | 400 | A user with this email already exists | Duplicate email |
| FIN-022 | 404 | The requested resource was not found | ID not found |
| FIN-023 | 403 | You do not have permission to perform this action | Insufficient role |
| FIN-024 | 403 | This user account is inactive | Deactivated account |
| FIN-999 | 500 | An unexpected error occurred. Please try again later | Unhandled exception |

---

## Business Logic Overview

### Key Design Decisions

**Soft Delete**
Users and records are never physically deleted. Users are marked `active = false`. Records are marked `deleted = true`. This preserves the complete audit trail and prevents orphaned foreign keys.

**Role Immutability**
A user's role is assigned at creation and cannot be changed via the update endpoint. This prevents privilege escalation — an ADMIN cannot silently elevate a VIEWER to ADMIN. To change a user's role, deactivate the account and create a new one with the correct role.

**BigDecimal for Money**
All monetary values use `BigDecimal` instead of `double` or `float`. This eliminates floating point precision errors which are unacceptable in financial systems.

**Two-Layer Access Control**
Security is enforced at two independent levels:
- URL level in `SecurityConfig` — blocks requests before they reach controllers
- Method level via `@PreAuthorize` — double-checks role inside the controller

**Dashboard Scope**
The dashboard shows system-wide aggregates — all records from all users. There is no per-user filtering. This is intentional as it represents the organization's overall financial position.

---

## Dependencies

```xml
<!-- Core -->
spring-boot-starter-web
spring-boot-starter-security
spring-boot-starter-data-jpa
spring-boot-starter-validation
spring-boot-devtools

<!-- Database -->
mysql-connector-j
flyway-core
flyway-mysql

<!-- JWT -->
jjwt-api         (0.12.5)
jjwt-impl        (0.12.5)
jjwt-jackson     (0.12.5)

<!-- Utilities -->
lombok

<!-- Testing -->
spring-boot-starter-test
spring-security-test
```

---

## Development Guide

### Adding a New Error Code

```java
// 1. Add to ErrorCodeEnum
NEW_ERROR("FIN-025", "Descriptive error message")

// 2. Add to request DTO annotation
@NotBlank(message = "NEW_ERROR")
private String field;

// 3. Or throw from service
throw new FinanceException(
    ErrorCodeEnum.NEW_ERROR.getErrorCode(),
    ErrorCodeEnum.NEW_ERROR.getErrorMessage(),
    HttpStatus.BAD_REQUEST
);
```

### Adding a Database Change

Never edit existing migration files. Create a new one:

```sql
-- src/main/resources/db/migration/V4__add_column_to_users.sql
ALTER TABLE users ADD COLUMN phone VARCHAR(20);
```

Flyway runs it automatically on next startup.

### Running Tests

```bash
# All tests
mvn test

# Specific class
mvn test -Dtest=UserServiceTest
```

---

## Troubleshooting

### Application Fails to Start

**`Access denied for user 'root'@'localhost'`**
- Wrong MySQL password in `application-local.properties`
- Update `spring.datasource.password` with your actual password

**`Communications link failure`**
- MySQL service is not running
- Windows: `services.msc` → find MySQL80 → Start
- Mac/Linux: `sudo service mysql start`

**`Flyway validation failed — checksum mismatch`**
- A migration file that already ran has been edited
- Never edit `V1`, `V2`, `V3` files — create a new `V4` instead

**`Lombok annotations not recognized`**
- Install Lombok plugin in your IDE
- Eclipse: Run Lombok installer JAR, restart Eclipse
- Enable annotation processing in IDE settings

### JWT Issues

**`FIN-020 Invalid email or password` on correct credentials**
- The BCrypt hash in the database does not match the password
- Run the fix query in MySQL Workbench:
  ```sql
  UPDATE users
  SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
  WHERE email = 'admin@zorvyn.io';
  ```
- Or generate a fresh hash from Spring and update manually

**`403 Forbidden` on valid endpoint**
- Token belongs to a VIEWER or ANALYST trying to access ADMIN endpoint
- Login with an ADMIN account and use that token

**`Port 8080 already in use`**
- Change port: `server.port=8081` in `application-local.properties`
- Or kill the process using the port

---

**Version:** 1.0.0  
**Last Updated:** April 2026  
**Maintained by:** Zorvyn FinTech Engineering# Finance Dashboard Backend

A robust, production-grade Spring Boot backend for financial data processing and access control. This system enables secure management of financial records — income and expense transactions — with comprehensive role-based access control, JWT authentication, and financial analytics.

---

## Table of Contents

1. [Tech Stack](#tech-stack)
2. [Project Structure](#project-structure)
3. [Getting Started](#getting-started)
4. [Configuration](#configuration)
5. [Authentication & Security](#authentication--security)
6. [API Endpoints](#api-endpoints)
7. [Database Schema](#database-schema)
8. [Error Handling](#error-handling)
9. [Business Logic Overview](#business-logic-overview)
10. [Dependencies](#dependencies)
11. [Development Guide](#development-guide)
12. [Troubleshooting](#troubleshooting)

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 17 | Programming language |
| Spring Boot | 3.2.4 | Application framework |
| Spring Security | 3.2.4 | Authentication and authorization |
| JWT (JJWT) | 0.12.5 | Token-based authentication |
| MySQL | 8.0+ | Relational database |
| Spring Data JPA | 3.2.4 | ORM and data access |
| Flyway | 10.0+ | Database migration management |
| Lombok | 1.18+ | Boilerplate code reduction |
| Spring Boot DevTools | 3.2.4 | Auto-restart during development |

---

## Project Structure

```
src/main/java/com/zorvyn/finance/
├── FinanceBackendApplication.java          → Application entry point
│
├── config/
│   └── SecurityConfig.java                → JWT filter chain, role rules, CORS
│
├── constant/
│   └── ErrorCodeEnum.java                 → All error codes FIN-001 to FIN-999
│
├── controller/
│   ├── AuthController.java                → POST /api/auth/login
│   ├── UserController.java                → User CRUD (ADMIN only)
│   ├── FinancialRecordController.java     → Record CRUD with filtering
│   └── DashboardController.java           → Financial analytics
│
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── UpdateUserRequest.java
│   │   └── FinancialRecordRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── FinancialRecordResponse.java
│       ├── DashboardResponse.java
│       └── ErrorResponse.java
│
├── exception/
│   ├── FinanceException.java              → Single custom exception with error code + HTTP status
│   └── GlobalExceptionHandler.java        → Centralized exception to JSON error mapping
│
├── model/
│   ├── User.java                          → users table entity
│   ├── FinancialRecord.java               → financial_records table entity
│   ├── Role.java                          → Enum: VIEWER, ANALYST, ADMIN
│   └── TransactionType.java               → Enum: INCOME, EXPENSE
│
├── repository/
│   ├── UserRepository.java                → JPA CRUD for User
│   ├── FinancialRecordRepository.java     → JPA + custom query fragment
│   └── custom/
│       ├── FinancialRecordCustomRepository.java      → Interface for complex queries
│       └── FinancialRecordCustomRepositoryImpl.java  → EntityManager implementation
│
├── security/
│   ├── JwtAuthFilter.java                 → Validates JWT on every request
│   ├── JwtUtils.java                      → Token generation and parsing
│   └── UserDetailsServiceImpl.java        → Loads user from DB for Spring Security
│
└── service/
    ├── AuthService.java / impl            → Login, token generation
    ├── UserService.java / impl            → User management
    ├── FinancialRecordService.java / impl → Record CRUD and filtering
    └── DashboardService.java / impl       → Financial analytics aggregation

src/main/resources/
├── application.properties                 → Common config, default profile = local
├── application-local.properties           → Local developer machine
├── application-dev.properties             → Shared development server
├── application-qa.properties              → QA testing environment
├── application-uat.properties             → User acceptance testing
├── application-prod.properties            → Production (uses environment variables)
└── db/migration/
    ├── V1__create_users_table.sql
    ├── V2__create_financial_records_table.sql
    └── V3__insert_default_admin.sql
```

---

## Getting Started

### Prerequisites

- Java 17+ — [Download](https://www.oracle.com/java/technologies/downloads/#java17)
- Maven 3.8+ — [Download](https://maven.apache.org/)
- MySQL 8.0+ — [Download](https://www.mysql.com/)
- Postman (for API testing)

### Step 1 — Clone the Repository

```bash
git clone <repository-url>
cd finance-backend
```

### Step 2 — Create the Database

```sql
CREATE DATABASE finance_db_local;
```

Or the application will create it automatically if `createDatabaseIfNotExist=true` is present in the URL.

### Step 3 — Configure Database Credentials

Edit `src/main/resources/application-local.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_db_local?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### Step 4 — Build the Project

```bash
mvn clean install
```

### Step 5 — Run the Application

```bash
mvn spring-boot:run
```

You should see this in the console:

```
INFO - Started FinanceBackendApplication in 5.x seconds
```

Flyway will automatically create all tables and seed the default admin.

### Step 6 — Default Admin Credentials

A default ADMIN account is created by Flyway migration `V3`:

```
Email:    admin@zorvyn.io
Password: Admin@123
Role:     ADMIN
```

> **Important:** Change this password before deploying to any shared environment.

---

## Configuration

### Environment Profiles

The default profile is `local`. Switch profiles using:

```bash
# Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# JAR
java -jar finance-backend.jar --spring.profiles.active=prod

# Environment variable (CI/CD)
export SPRING_PROFILES_ACTIVE=prod
```

| Profile | Use Case | SQL Logging | Log Level | Pool Size |
|---|---|---|---|---|
| `local` | Developer machine | Enabled | DEBUG | Default |
| `dev` | Shared dev server | Enabled | DEBUG | 5 |
| `qa` | QA testing | Disabled | INFO | 5 |
| `uat` | User acceptance | Disabled | WARN | 10 |
| `prod` | Production | Disabled | ERROR | 20 |

### Production Environment Variables

In production, never hardcode credentials. Use environment variables:

```bash
export DB_URL=jdbc:mysql://prod-server:3306/finance_db
export DB_USERNAME=finance_user
export DB_PASSWORD=strong_password
export JWT_SECRET=your_256_bit_secret_key
```

These map to `application-prod.properties`:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
app.jwt.secret=${JWT_SECRET}
```

---

## Authentication & Security

### Authentication Flow

```
1. Admin creates a user account
   POST /api/users  (ADMIN token required)

2. User logs in
   POST /api/auth/login  →  receives JWT token

3. User includes token in every subsequent request
   Authorization: Bearer <token>

4. JwtAuthFilter validates token on every request
   Valid   → request proceeds
   Invalid → 401 Unauthorized
   No role → 403 Forbidden
```

### JWT Token Details

| Property | Value |
|---|---|
| Type | Bearer token |
| Algorithm | HS256 |
| Expiry | 24 hours (configurable) |
| Header | `Authorization: Bearer <token>` |

### Role-Based Access Control

| Action | VIEWER | ANALYST | ADMIN |
|---|---|---|---|
| Login | ✅ | ✅ | ✅ |
| View records | ✅ | ✅ | ✅ |
| View dashboard | ✅ | ✅ | ✅ |
| Create record | ❌ | ❌ | ✅ |
| Update record | ❌ | ❌ | ✅ |
| Delete record | ❌ | ❌ | ✅ |
| Manage users | ❌ | ❌ | ✅ |

> **Design decision:** Role is assigned at user creation and is intentionally immutable. Allowing role changes would enable privilege escalation attacks.

### Security Features

- BCrypt password hashing (strength 10)
- JWT validation on every protected request
- Stateless sessions — no server-side session storage
- Role enforcement at both URL level (`SecurityConfig`) and method level (`@PreAuthorize`)
- Soft delete for both users and records — data preserved for audit trail
- SQL injection prevention via JPA parameterized queries
- Generic error messages to prevent information leakage

---

## API Endpoints

### Authentication

#### `POST /api/auth/login`

Authenticate and receive a JWT token. No authorization header required.

**Request Body:**
```json
{
  "email": "admin@zorvyn.io",
  "password": "Admin@123"
}
```

**Response `200 OK`:**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "email": "admin@zorvyn.io",
    "fullName": "System Admin",
    "role": "ADMIN",
    "active": true,
    "createdAt": "2026-04-06T10:30:00"
  }
}
```

---

### User Management — ADMIN Only

All endpoints require `Authorization: Bearer <token>` with ADMIN role.

#### `POST /api/users` — Create User

**Request Body:**
```json
{
  "fullName": "Jane Smith",
  "email": "jane@zorvyn.io",
  "password": "secure123",
  "role": "ANALYST"
}
```

**Response `201 Created`:**
```json
{
  "id": 2,
  "email": "jane@zorvyn.io",
  "fullName": "Jane Smith",
  "role": "ANALYST",
  "active": true,
  "createdAt": "2026-04-06T10:30:00"
}
```

#### `GET /api/users` — List All Users

**Response `200 OK`:** Array of user objects.

#### `GET /api/users/{id}` — Get User by ID

**Response `200 OK`:** Single user object.

#### `PUT /api/users/{id}` — Update User

Only `fullName` and `active` are updatable. Role is immutable.

**Request Body:**
```json
{
  "fullName": "Jane Doe",
  "active": false
}
```

**Response `200 OK`:** Updated user object.

#### `DELETE /api/users/{id}` — Deactivate User

Soft delete — marks user as `active = false`. Record is preserved.

**Response `200 OK`:**
```json
{
  "message": "User deactivated successfully"
}
```

---

### Financial Records

#### `POST /api/records` — Create Record *(ADMIN only)*

**Request Body:**
```json
{
  "amount": 50000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "April salary"
}
```

**Response `201 Created`:**
```json
{
  "id": 1,
  "amount": 50000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "April salary",
  "createdByName": "System Admin",
  "createdAt": "2026-04-06T10:30:00",
  "updatedAt": "2026-04-06T10:30:00"
}
```

#### `GET /api/records` — List Records *(VIEWER and above)*

Supports filtering and pagination via query parameters.

| Parameter | Type | Example | Description |
|---|---|---|---|
| `type` | String | `INCOME` | Filter by transaction type |
| `category` | String | `Salary` | Filter by category |
| `from` | Date | `2026-01-01` | Filter from date (inclusive) |
| `to` | Date | `2026-04-30` | Filter to date (inclusive) |
| `page` | Integer | `0` | Page number (0-indexed) |
| `size` | Integer | `10` | Page size |

All parameters are optional and combinable:
```
GET /api/records?type=EXPENSE&category=Rent&from=2026-01-01&page=0&size=10
```

**Response `200 OK`:**
```json
{
  "content": [...],
  "totalElements": 42,
  "totalPages": 5,
  "number": 0,
  "size": 10
}
```

#### `GET /api/records/{id}` — Get Record *(VIEWER and above)*

**Response `200 OK`:** Single record object.

#### `PUT /api/records/{id}` — Update Record *(ADMIN only)*

**Request Body:** Same as create. All fields required.

**Response `200 OK`:** Updated record object.

#### `DELETE /api/records/{id}` — Delete Record *(ADMIN only)*

Soft delete — marks `deleted = true`. Record preserved for audit.

**Response `200 OK`:**
```json
{
  "message": "Record deleted successfully"
}
```

---

### Dashboard — VIEWER and Above

#### `GET /api/dashboard/summary`

Returns complete financial analytics.

**Response `200 OK`:**
```json
{
  "totalIncome": 85000.00,
  "totalExpenses": 42000.00,
  "netBalance": 43000.00,
  "incomeByCategory": {
    "Salary": 60000.00,
    "Freelance": 25000.00
  },
  "expenseByCategory": {
    "Rent": 20000.00,
    "Utilities": 5000.00,
    "Food": 17000.00
  },
  "monthlyTrends": [
    {
      "month": "2026-03",
      "income": 15000.00,
      "expense": 8000.00,
      "net": 7000.00
    },
    {
      "month": "2026-04",
      "income": 20000.00,
      "expense": 9000.00,
      "net": 11000.00
    }
  ],
  "recentActivity": [
    {
      "id": 5,
      "amount": 5000.00,
      "type": "EXPENSE",
      "category": "Rent",
      "date": "2026-04-01",
      "createdByName": "System Admin",
      "createdAt": "2026-04-06T09:00:00"
    }
  ]
}
```

---

## Database Schema

### `users` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `full_name` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(100) | NOT NULL, UNIQUE |
| `password` | VARCHAR(255) | NOT NULL (BCrypt hashed) |
| `role` | ENUM | NOT NULL — VIEWER, ANALYST, ADMIN |
| `active` | TINYINT(1) | NOT NULL, DEFAULT 1 |
| `created_at` | DATETIME | NOT NULL |
| `updated_at` | DATETIME | — |

### `financial_records` Table

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `amount` | DECIMAL(15,2) | NOT NULL |
| `type` | ENUM | NOT NULL — INCOME, EXPENSE |
| `category` | VARCHAR(100) | NOT NULL |
| `date` | DATE | NOT NULL |
| `notes` | VARCHAR(500) | Nullable |
| `deleted` | TINYINT(1) | NOT NULL, DEFAULT 0 |
| `created_by` | BIGINT | NOT NULL, FK → users.id |
| `created_at` | DATETIME | NOT NULL |
| `updated_at` | DATETIME | — |

**Indexes:** `type`, `category`, `date`, `deleted` — for fast filtering.

### Entity Relationship

```
users (1) ──────────── (many) financial_records
  id ◄──────────────────── created_by (FK)
```

### Database Migrations (Flyway)

Migrations run automatically on startup in order:

| File | Description |
|---|---|
| `V1__create_users_table.sql` | Creates the users table |
| `V2__create_financial_records_table.sql` | Creates financial_records table with indexes |
| `V3__insert_default_admin.sql` | Seeds default admin account |

> **Rule:** Never edit an already-executed migration file. Always create a new `V{n}__description.sql` for changes.

---

## Error Handling

### Error Response Format

Every error — validation, business logic, or server — returns the same consistent shape:

```json
{
  "errorCode": "FIN-005",
  "errorMessage": "email must be a valid email address"
}
```

### How It Works

```
Request with invalid field
        ↓
@NotBlank(message = "EMAIL_BLANK") triggers
        ↓
GlobalExceptionHandler catches MethodArgumentNotValidException
        ↓
ErrorCodeEnum.valueOf("EMAIL_BLANK") → looks up error code + message
        ↓
Returns ErrorResponse { errorCode, errorMessage }
```

### Complete Error Code Reference

| Code | HTTP | Message | Trigger |
|---|---|---|---|
| FIN-001 | 400 | fullName must not be blank | Missing name |
| FIN-002 | 400 | fullName must be at least 2 characters | Name too short |
| FIN-003 | 400 | fullName must not exceed 100 characters | Name too long |
| FIN-004 | 400 | email must not be blank | Missing email |
| FIN-005 | 400 | email must be a valid email address | Invalid email format |
| FIN-006 | 400 | password must not be blank | Missing password |
| FIN-007 | 400 | password must be at least 6 characters | Password too short |
| FIN-008 | 400 | role must not be null (VIEWER, ANALYST, ADMIN) | Missing role |
| FIN-009 | 400 | role must be one of: VIEWER, ANALYST, ADMIN | Invalid role value |
| FIN-010 | 400 | active must be true or false | Invalid boolean |
| FIN-011 | 400 | amount must not be null | Missing amount |
| FIN-012 | 400 | amount must be greater than zero | Zero or negative |
| FIN-013 | 400 | amount format is invalid (max 13 digits, 2 decimals) | Precision exceeded |
| FIN-014 | 400 | type must not be null (INCOME or EXPENSE) | Missing type |
| FIN-015 | 400 | type must be one of: INCOME, EXPENSE | Invalid type value |
| FIN-016 | 400 | category must not be blank | Missing category |
| FIN-017 | 400 | category must not exceed 100 characters | Category too long |
| FIN-018 | 400 | date must not be null (format: yyyy-MM-dd) | Missing date |
| FIN-019 | 400 | notes must not exceed 500 characters | Notes too long |
| FIN-020 | 401 | Invalid email or password | Wrong credentials |
| FIN-021 | 400 | A user with this email already exists | Duplicate email |
| FIN-022 | 404 | The requested resource was not found | ID not found |
| FIN-023 | 403 | You do not have permission to perform this action | Insufficient role |
| FIN-024 | 403 | This user account is inactive | Deactivated account |
| FIN-999 | 500 | An unexpected error occurred. Please try again later | Unhandled exception |

---

## Business Logic Overview

### Key Design Decisions

**Soft Delete**
Users and records are never physically deleted. Users are marked `active = false`. Records are marked `deleted = true`. This preserves the complete audit trail and prevents orphaned foreign keys.

**Role Immutability**
A user's role is assigned at creation and cannot be changed via the update endpoint. This prevents privilege escalation — an ADMIN cannot silently elevate a VIEWER to ADMIN. To change a user's role, deactivate the account and create a new one with the correct role.

**BigDecimal for Money**
All monetary values use `BigDecimal` instead of `double` or `float`. This eliminates floating point precision errors which are unacceptable in financial systems.

**Two-Layer Access Control**
Security is enforced at two independent levels:
- URL level in `SecurityConfig` — blocks requests before they reach controllers
- Method level via `@PreAuthorize` — double-checks role inside the controller

**Dashboard Scope**
The dashboard shows system-wide aggregates — all records from all users. There is no per-user filtering. This is intentional as it represents the organization's overall financial position.

---

## Dependencies

```xml
<!-- Core -->
spring-boot-starter-web
spring-boot-starter-security
spring-boot-starter-data-jpa
spring-boot-starter-validation
spring-boot-devtools

<!-- Database -->
mysql-connector-j
flyway-core
flyway-mysql

<!-- JWT -->
jjwt-api         (0.12.5)
jjwt-impl        (0.12.5)
jjwt-jackson     (0.12.5)

<!-- Utilities -->
lombok

<!-- Testing -->
spring-boot-starter-test
spring-security-test
```

---

## Development Guide

### Adding a New Error Code

```java
// 1. Add to ErrorCodeEnum
NEW_ERROR("FIN-025", "Descriptive error message")

// 2. Add to request DTO annotation
@NotBlank(message = "NEW_ERROR")
private String field;

// 3. Or throw from service
throw new FinanceException(
    ErrorCodeEnum.NEW_ERROR.getErrorCode(),
    ErrorCodeEnum.NEW_ERROR.getErrorMessage(),
    HttpStatus.BAD_REQUEST
);
```

### Adding a Database Change

Never edit existing migration files. Create a new one:

```sql
-- src/main/resources/db/migration/V4__add_column_to_users.sql
ALTER TABLE users ADD COLUMN phone VARCHAR(20);
```

Flyway runs it automatically on next startup.

### Running Tests

```bash
# All tests
mvn test

# Specific class
mvn test -Dtest=UserServiceTest
```

---

## Troubleshooting

### Application Fails to Start

**`Access denied for user 'root'@'localhost'`**
- Wrong MySQL password in `application-local.properties`
- Update `spring.datasource.password` with your actual password

**`Communications link failure`**
- MySQL service is not running
- Windows: `services.msc` → find MySQL80 → Start
- Mac/Linux: `sudo service mysql start`

**`Flyway validation failed — checksum mismatch`**
- A migration file that already ran has been edited
- Never edit `V1`, `V2`, `V3` files — create a new `V4` instead

**`Lombok annotations not recognized`**
- Install Lombok plugin in your IDE
- Eclipse: Run Lombok installer JAR, restart Eclipse
- Enable annotation processing in IDE settings

### JWT Issues

**`FIN-020 Invalid email or password` on correct credentials**
- The BCrypt hash in the database does not match the password
- Run the fix query in MySQL Workbench:
  ```sql
  UPDATE users
  SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
  WHERE email = 'admin@zorvyn.io';
  ```
- Or generate a fresh hash from Spring and update manually

**`403 Forbidden` on valid endpoint**
- Token belongs to a VIEWER or ANALYST trying to access ADMIN endpoint
- Login with an ADMIN account and use that token

**`Port 8080 already in use`**
- Change port: `server.port=8081` in `application-local.properties`
- Or kill the process using the port

---

**Version:** 1.0.0  
**Last Updated:** April 2026  
**Maintained by:** Zorvyn FinTech Engineering