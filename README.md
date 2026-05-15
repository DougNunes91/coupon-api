# Coupon API

REST API for coupon management built with **Spring Boot 3.5** and **Java 17**.

Business rules are encapsulated in the `Coupon` domain object (see [Coupon.java](src/main/java/com/douglas/couponapi/domain/Coupon.java)).

## Stack

- Java 17 (LTS)
- Spring Boot 3.5.14 — Web, Data JPA, Validation
- H2 in-memory database
- springdoc-openapi (Swagger UI)
- JaCoCo (coverage check ≥ 80%)
- JUnit 5 + Mockito + MockMvc + AssertJ
- Docker + Docker Compose

## Endpoints

| Method | Path           | Description                                   |
|--------|----------------|-----------------------------------------------|
| POST   | `/coupon`      | Create a coupon                               |
| GET    | `/coupon`      | List active (non-deleted) coupons             |
| GET    | `/coupon/{id}` | Get an active coupon by id                    |
| DELETE | `/coupon/{id}` | Soft-delete a coupon                          |

### Create payload

```json
{
  "code": "ABC123",
  "description": "Holiday deal",
  "discountValue": 1.50,
  "expirationDate": "2026-12-31",
  "published": true
}
```

## Business rules

**Create**
- `code`, `description`, `discountValue`, `expirationDate` are required.
- `code` is alphanumeric with exactly **6 characters**. Special characters in the input are stripped before persisting and returning.
- `discountValue` minimum **0.5**, no maximum.
- `expirationDate` cannot be in the past.
- A coupon may be created already published.

**Delete**
- Soft delete: the row is preserved with `deletedAt` set; original fields stay intact.
- Deleting an already-deleted coupon returns `409 Conflict`.

## Running locally

```bash
./mvnw spring-boot:run
```

App on `http://localhost:8080`.

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:couponsdb`, user `sa`, no password)

## Running tests

```bash
./mvnw verify
```

JaCoCo report is generated at `target/site/jacoco/index.html`. The build fails if coverage drops below 80% (excluding `CouponApiApplication` and `config.*`).

## Running with Docker

```bash
docker compose up --build
```

The container exposes port `8080`.

## Project layout

```
src/main/java/com/douglas/couponapi
├── application          # Use-case orchestration (CouponService)
├── domain               # Rich domain object Coupon + domain exceptions
├── infrastructure       # JPA repository
├── web                  # REST controller, DTOs, exception handler
└── config               # OpenAPI configuration
```
