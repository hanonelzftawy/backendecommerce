# 🛒 Secure E-Commerce Order & Notification Service

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6-brightgreen?logo=springsecurity)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-HMAC--SHA256-red)
![License](https://img.shields.io/badge/License-MIT-yellow)

A secure, production-ready RESTful backend for an e-commerce platform built with **Spring Boot 3**. The system handles user authentication (JWT), product catalog management, promotional discount codes, order processing with stock validation, and asynchronous email notifications — all protected by role-based access control.

---

##  Table of Contents

- [Technologies Used](#-technologies-used)
- [Architecture Overview](#-architecture-overview)
- [Prerequisites](#-prerequisites)
- [Environment Configuration](#-environment-configuration)
- [Build & Run](#-build--run)
- [API Overview & Roles](#-api-overview--roles)
- [API Endpoints Reference](#-api-endpoints-reference)
- [Default Admin Setup](#-default-admin-setup)
- [Error Handling](#-error-handling)
- [Deliverables](#-deliverables)

---

## 🛠 Technologies Used

| Layer            | Technology                                        |
|------------------|---------------------------------------------------|
| Language         | Java 17                                           |
| Framework        | Spring Boot 3.2.5                                 |
| Security         | Spring Security 6 + JWT (jjwt 0.11.5, HMAC-SHA256) |
| Persistence      | Spring Data JPA + Hibernate                       |
| Database         | MySQL 8.0                                         |
| Mapping          | MapStruct 1.5.5                                   |
| Validation       | Jakarta Bean Validation                           |
| Email            | Spring Mail (Gmail SMTP)                          |
| Boilerplate      | Lombok 1.18.30                                    |
| Build Tool       | Apache Maven                                      |

---

## 🏗 Architecture Overview

```
┌──────────────┐     ┌──────────────────┐     ┌──────────────────┐     ┌────────────┐
│   Client /   │────▶│   Controllers    │────▶│   Service Layer  │────▶│ Repository │──▶ MySQL
│   Postman    │◀────│  (REST + @Valid) │◀────│ (Business Logic) │◀────│  (JPA)     │
└──────────────┘     └──────────────────┘     └──────────────────┘     └────────────┘
                              │                        │
                     ┌────────┴────────┐      ┌────────┴────────┐
                     │ JWT Auth Filter │      │  Email Service  │
                     │ (OncePerRequest)│      │    (@Async)     │
                     └─────────────────┘      └─────────────────┘
```

- **Stateless Authentication** — Every request is authenticated via a `Bearer` JWT token. No server-side sessions.
- **Role-Based Authorization** — `ROLE_ADMIN` and `ROLE_CUSTOMER` enforced via `@PreAuthorize`.
- **MapStruct DTOs** — Entity ↔ DTO mapping generated at compile time. No entity ever leaks to the API layer.
- **Async Email** — Order confirmation emails are sent on a separate thread; failures are logged and never roll back the order transaction.

---

##  Prerequisites

Ensure the following are installed on your machine:

| Requirement        | Version  | Check Command          |
|--------------------|----------|------------------------|
| **JDK**            | 17+      | `java -version`        |
| **Apache Maven**   | 3.8+     | `mvn -version`         |
| **MySQL Server**   | 8.0+     | `mysql --version`      |

> **Optional:** A Gmail account with an [App Password](https://support.google.com/accounts/answer/185833) enabled for SMTP email notifications.

---

##  Environment Configuration

The application loads its configuration from two files in `src/main/resources/`:

### 1. `application.properties` (committed)

Contains all non-sensitive configuration. Key defaults:

```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/e-commerce
spring.jpa.hibernate.ddl-auto=update
jwt.expiration=3600000                   # 1 hour
jwt.refresh-token.expiration=604800000   # 7 days
```

### 2. `env.properties` (create manually — **do NOT commit**)

Create this file at `src/main/resources/env.properties` with your local credentials:

```properties
# ── Database ──────────────────────────────
db.username=root
db.password=your_mysql_password

# ── Gmail SMTP (for order confirmation emails) ──
mail.username=your_email@gmail.com
mail.password=your_gmail_app_password
```

### 3. JWT Secret

The JWT signing key is configured in `application.properties`:

```properties
jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
```


---

## Build & Run

### 1. Create the database

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS \`e-commerce\`;"
```

### 2. Compile the project

```bash
mvn clean install
```

### 3. Run the application

**Option A — Maven:**
```bash
mvn spring-boot:run
```

**Option B — Executable JAR:**
```bash
java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
```


---

##  API Overview & Roles

| Domain         | Base URL            | Access              | Description                                  |
|----------------|---------------------|----------------------|----------------------------------------------|
| **Auth**       | `/api/auth`         | 🌐 Public           | User registration and JWT login              |
| **Products**   | `/api/products`     | 🔒 `ROLE_ADMIN`     | CRUD operations for the product catalog      |
| **Promocodes** | `/api/promocodes`   | 🔒 `ROLE_ADMIN`     | CRUD operations for promotional discount codes |
| **Orders**     | `/api/orders`       | 🔒 `ROLE_CUSTOMER` / `ROLE_ADMIN` | Place orders and view order history |

> **Authentication Flow:** Register → Login (receive JWT) → Include `Authorization: Bearer <token>` in all subsequent requests.

---

##  API Endpoints Reference

### Auth — `/api/auth`

| Method | Endpoint    | Access | Description                              |
|--------|-------------|--------|------------------------------------------|
| POST   | `/register` | Public | Register a new user (defaults to CUSTOMER) |
| POST   | `/login`    | Public | Authenticate and receive a JWT token     |

<details>
<summary><strong>Request / Response Examples</strong></summary>

**POST `/api/auth/register`**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "secret123"
}
```

**POST `/api/auth/login`**
```json
{
  "email": "john@example.com",
  "password": "secret123"
}
```
→ Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```
</details>

---

### Products — `/api/products`

| Method | Endpoint   | Access | Status | Description               |
|--------|------------|--------|--------|---------------------------|
| POST   | `/`        | ADMIN  | 201    | Create a new product      |
| PUT    | `/{id}`    | ADMIN  | 200    | Update an existing product|
| DELETE | `/{id}`    | ADMIN  | 204    | Delete a product          |
| GET    | `/`        | Any*   | 200    | List all products         |

> *GET `/api/products` is accessible to any authenticated user.

<details>
<summary><strong>Request Example</strong></summary>

**POST `/api/products`**
```json
{
  "name": "Wireless Headphones",
  "price": 49.99,
  "stock": 150
}
```
</details>

---

### Promocodes — `/api/promocodes`

| Method | Endpoint   | Access | Status | Description                |
|--------|------------|--------|--------|----------------------------|
| POST   | `/`        | ADMIN  | 201    | Create a new promo code    |
| PUT    | `/{id}`    | ADMIN  | 200    | Update an existing promo code |
| DELETE | `/{id}`    | ADMIN  | 204    | Delete a promo code        |

<details>
<summary><strong>Request Examples</strong></summary>

**POST `/api/promocodes`**
```json
{
  "code": "SUMMER25",
  "discountType": "PERCENTAGE",
  "discountValue": 25.00,
  "expiryDate": "2026-12-31",
  "maxUsage": 100
}
```

**PUT `/api/promocodes/1`**
```json
{
  "code": "SUMMER30",
  "discountType": "PERCENTAGE",
  "discountValue": 30.00,
  "expiryDate": "2027-06-30",
  "maxUsage": 200
}
```

> `discountType` accepts: `PERCENTAGE` or `FIXED_AMOUNT`
</details>

---

### Orders — `/api/orders`

| Method | Endpoint | Access           | Status | Description              |
|--------|----------|------------------|--------|--------------------------|
| POST   | `/`      | CUSTOMER         | 201    | Place a new order        |
| GET    | `/`      | CUSTOMER / ADMIN | 200    | List orders (paginated)  |

> - **CUSTOMER** sees only their own orders.
> - **ADMIN** sees all orders across the system.
> - An **async email notification** is sent to the customer upon successful order creation.

<details>
<summary><strong>Request Example</strong></summary>

**POST `/api/orders`**
```json
{
  "items": [
    { "productId": 1, "quantity": 2 },
    { "productId": 3, "quantity": 1 }
  ],
  "promoCode": "SUMMER25"
}
```

> `promoCode` is optional. Omit the field or set it to `null` to order without a discount.

**GET `/api/orders?page=0&size=10&sort=createdAt,desc`**

</details>

---

##  Default Admin Setup

The very **first user** to register via `POST /api/auth/register` is **automatically assigned `ROLE_ADMIN`**. All subsequent registrations default to `ROLE_CUSTOMER`.

**Recommended setup flow:**

```
1.  POST /api/auth/register  →  First user = ADMIN
2.  POST /api/auth/login     →  Get admin JWT token
3.  POST /api/products       →  Create products (as ADMIN)
4.  POST /api/promocodes     →  Create promo codes (as ADMIN)
5.  PUT  /api/promocodes/1   →  Update a promo code (as ADMIN)
6.  POST /api/auth/register  →  Second user = CUSTOMER
7.  POST /api/auth/login     →  Get customer JWT token
8.  POST /api/orders         →  Place an order (as CUSTOMER)
9.  GET  /api/orders         →  View orders (as either role)
```


---

## 📁 Project Structure

```
src/main/java/com/ecommerce/ecommerce/
├── config/                     # Security config, JWT filter
│   ├── SecurityConfig.java
│   ├── JwtAuthenticationFilter.java
│   └── AppConfig.java
├── controller/                 # REST controllers
│   ├── AuthController.java
│   ├── ProductController.java
│   ├── PromocodeController.java
│   └── OrderController.java
├── dto/                        # Request/Response DTOs
│   ├── auth/
│   ├── response/
│   ├── ProductRequest.java
│   ├── PromocodeRequest.java
│   ├── OrderRequest.java
│   └── OrderItemRequest.java
├── exception/                  # Custom exceptions + global handler
│   ├── GlobalExceptionHandler.java
│   ├── ErrorResponse.java
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   ├── BadRequestException.java
│   ├── InvalidPromocodeException.java
│   └── InsufficientStockException.java
├── mapper/                     # MapStruct mappers
│   ├── ProductMapper.java
│   ├── PromocodeMapper.java
│   └── OrderMapper.java
├── model/                      # JPA entities
│   ├── User.java
│   ├── Product.java
│   ├── Promocode.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── enums/
├── repo/                       # Spring Data JPA repositories
│   ├── UserRepository.java
│   ├── ProductRepository.java
│   ├── PromocodeRepository.java
│   ├── OrderRepository.java
│   └── OrderItemRepository.java
└── service/                    # Business logic (interface + impl)
    ├── AuthService.java
    ├── JwtService.java
    ├── CustomUserDetailsService.java
    ├── ProductService.java / ProductServiceImpl.java
    ├── PromocodeService.java / PromocodeServiceImpl.java
    ├── OrderService.java / OrderServiceImpl.java
    └── EmailService.java / EmailServiceImpl.java
```

---

## 📦 Deliverables

| Item                  | Location                             | Description                                          |
|-----------------------|--------------------------------------|------------------------------------------------------|
| Source Code           | `src/`                               | Complete Spring Boot application                     |
| HTTP Requests         | `requests.http`                      | IntelliJ / VS Code REST Client file for all endpoints |
| Postman Collection    | `postman/ecommerce-api.postman_collection.json` | Pre-configured requests for all endpoints  |
| This README           | `README.md`                          | Full project documentation                           |



