# Multi-tenant Commerce Ingestion Platform

A production-ready, scalable Java backend system that supports multiple organizations, where each organization can operate multiple eCommerce websites. The platform centralizes order, fulfillment, and tracking information with full CRUD APIs.

## Overview

This platform implements a multi-tenant architecture with the following entity hierarchy:

```
Organization (Tenant)
    └── Website (Store)
            └── Order
                    └── Fulfillment
                            └── Tracking
```

Each organization is isolated, and all data operations are scoped to the tenant level.

## Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17+ | Programming Language |
| Spring Boot | 3.2.0 | Application Framework |
| Spring Data JPA | 3.2.0 | Data Access Layer |
| Hibernate | 6.3.1 | ORM Framework |
| MySQL | 8.0+ | Production Database |
| H2 | 2.2.x | Development/Testing Database |
| MapStruct | 1.5.5 | DTO-Entity Mapping |
| Lombok | 1.18.30 | Boilerplate Reduction |
| SpringDoc OpenAPI | 2.3.0 | API Documentation |
| Maven | 3.9+ | Build Tool |

## Prerequisites

- **Java 17** or higher ([Download](https://adoptium.net/))
- **Maven 3.9+** ([Download](https://maven.apache.org/download.cgi))
- **MySQL 8.0+** (optional - H2 is used by default)

Verify installations:
```bash
java -version
mvn -version
```

## Database Setup

### Option 1: H2 In-Memory Database (Default - No Setup Required)

The application uses H2 in-memory database by default. Just run the application and it works out of the box.

- H2 Console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:commerce_db`
- Username: `sa`
- Password: (empty)

### Option 2: MySQL Database

1. Install and start MySQL 8.0+

2. Create the database:
```sql
CREATE DATABASE logistics_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

3. Update credentials in `src/main/resources/application.yml` under the `mysql` profile, or set environment variables.

4. Run with MySQL profile:
```bash
mvn spring-boot:run -Dspring.profiles.active=mysql
```

## Build and Run

### Build the Project

```bash
# Clone the repository
cd Java-coding-challege

# Build (skip tests for faster build)
mvn clean install -DskipTests

# Build with tests
mvn clean install
```

### Run the Application

```bash
# Run with H2 (default)
mvn spring-boot:run

# Run with MySQL
mvn spring-boot:run -Dspring.profiles.active=mysql
```

The application starts at: **http://localhost:8080**

### Run Tests

```bash
mvn test
```

## API Documentation

Interactive API documentation is available via Swagger UI:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## API Endpoints Summary

| Resource | Endpoints |
|----------|-----------|
| Organizations | `POST/GET/PUT/PATCH/DELETE /organizations` |
| Websites | `POST/GET/PUT/PATCH/DELETE /organizations/{orgId}/websites` |
| Orders | `POST/GET/PUT/PATCH/DELETE /orders` |
| Fulfillments | `POST/GET/PUT/PATCH/DELETE /orders/{orderId}/fulfillments` |
| Tracking | `POST/GET/PUT/PATCH/DELETE /fulfillments/{fulfillmentId}/tracking` |

All list endpoints support:
- **Pagination**: `?page=0&size=50`
- **Sorting**: `?sort=createdAt,desc`
- **Date filtering**: `?from=2024-01-01T00:00:00&to=2024-12-31T23:59:59`

## Sample API Requests

### 1. Create Organization

```bash
curl -X POST http://localhost:8080/organizations \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corporation",
    "externalId": "ACME-001",
    "status": "ACTIVE"
  }'
```

**Response:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Acme Corporation",
  "externalId": "ACME-001",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### 2. Create Website

```bash
curl -X POST http://localhost:8080/organizations/{orgId}/websites \
  -H "Content-Type: application/json" \
  -d '{
    "code": "acme-shop",
    "name": "Acme Online Store",
    "platform": "SHOPIFY",
    "domain": "shop.acme.com",
    "status": "ACTIVE"
  }'
```

**Response:**
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "orgId": "550e8400-e29b-41d4-a716-446655440000",
  "code": "acme-shop",
  "name": "Acme Online Store",
  "platform": "SHOPIFY",
  "domain": "shop.acme.com",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:35:00",
  "updatedAt": "2024-01-15T10:35:00"
}
```

### 3. Create Order

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orgId": "550e8400-e29b-41d4-a716-446655440000",
    "websiteId": "660e8400-e29b-41d4-a716-446655440001",
    "externalOrderId": "ORD-2024-001",
    "externalOrderNumber": "#1001",
    "status": "CREATED",
    "financialStatus": "PAID",
    "fulfillmentStatus": "UNFULFILLED",
    "customerEmail": "customer@example.com",
    "orderTotal": 149.99,
    "currency": "USD"
  }'
```

**Response:**
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "orgId": "550e8400-e29b-41d4-a716-446655440000",
  "websiteId": "660e8400-e29b-41d4-a716-446655440001",
  "externalOrderId": "ORD-2024-001",
  "externalOrderNumber": "#1001",
  "status": "CREATED",
  "financialStatus": "PAID",
  "fulfillmentStatus": "UNFULFILLED",
  "customerEmail": "customer@example.com",
  "orderTotal": 149.99,
  "currency": "USD",
  "ingestedAt": "2024-01-15T10:40:00",
  "createdAt": "2024-01-15T10:40:00",
  "updatedAt": "2024-01-15T10:40:00"
}
```

### 4. Create Fulfillment

```bash
curl -X POST http://localhost:8080/orders/{orderId}/fulfillments \
  -H "Content-Type: application/json" \
  -d '{
    "externalFulfillmentId": "FUL-2024-001",
    "status": "SHIPPED",
    "carrier": "UPS",
    "serviceLevel": "Ground",
    "shipFromLocation": "Warehouse A"
  }'
```

**Response:**
```json
{
  "id": "880e8400-e29b-41d4-a716-446655440003",
  "orderId": "770e8400-e29b-41d4-a716-446655440002",
  "externalFulfillmentId": "FUL-2024-001",
  "status": "SHIPPED",
  "carrier": "UPS",
  "serviceLevel": "Ground",
  "shipFromLocation": "Warehouse A",
  "shippedAt": null,
  "deliveredAt": null,
  "createdAt": "2024-01-15T10:45:00",
  "updatedAt": "2024-01-15T10:45:00"
}
```

### 5. Create Tracking

```bash
curl -X POST http://localhost:8080/fulfillments/{fulfillmentId}/tracking \
  -H "Content-Type: application/json" \
  -d '{
    "trackingNumber": "1Z999AA10123456784",
    "carrier": "UPS",
    "trackingUrl": "https://ups.com/track?num=1Z999AA10123456784",
    "status": "IN_TRANSIT",
    "isPrimary": true
  }'
```

**Response:**
```json
{
  "id": "990e8400-e29b-41d4-a716-446655440004",
  "fulfillmentId": "880e8400-e29b-41d4-a716-446655440003",
  "trackingNumber": "1Z999AA10123456784",
  "carrier": "UPS",
  "trackingUrl": "https://ups.com/track?num=1Z999AA10123456784",
  "status": "IN_TRANSIT",
  "isPrimary": true,
  "lastEventAt": null,
  "createdAt": "2024-01-15T10:50:00",
  "updatedAt": "2024-01-15T10:50:00"
}
```

### 6. Search Orders with Filters

```bash
curl "http://localhost:8080/orders?orgId={orgId}&status=CREATED&financialStatus=PAID&page=0&size=10&sort=createdAt,desc"
```

### 7. List Organizations with Pagination

```bash
curl "http://localhost:8080/organizations?page=0&size=20&sort=name,asc"
```

## Project Structure

```
src/
├── main/
│   ├── java/com/fenix/commerce/
│   │   ├── CommercePlatformApplication.java    # Application entry point
│   │   │
│   │   ├── config/
│   │   │   └── OpenApiConfig.java              # Swagger/OpenAPI configuration
│   │   │
│   │   ├── controller/                         # REST Controllers
│   │   │   ├── OrganizationController.java
│   │   │   ├── WebsiteController.java
│   │   │   ├── OrderController.java
│   │   │   ├── FulfillmentController.java
│   │   │   └── TrackingController.java
│   │   │
│   │   ├── dto/                                # Data Transfer Objects
│   │   │   ├── PagedResponse.java
│   │   │   ├── organization/
│   │   │   │   ├── OrganizationCreateRequest.java
│   │   │   │   ├── OrganizationUpdateRequest.java
│   │   │   │   ├── OrganizationPatchRequest.java
│   │   │   │   └── OrganizationResponse.java
│   │   │   ├── website/
│   │   │   ├── order/
│   │   │   ├── fulfillment/
│   │   │   └── tracking/
│   │   │
│   │   ├── entity/                             # JPA Entities
│   │   │   ├── BaseEntity.java
│   │   │   ├── Organization.java
│   │   │   ├── Website.java
│   │   │   ├── Order.java
│   │   │   ├── Fulfillment.java
│   │   │   ├── Tracking.java
│   │   │   └── enums/
│   │   │       ├── OrgStatus.java
│   │   │       ├── Platform.java
│   │   │       ├── OrderStatus.java
│   │   │       ├── FinancialStatus.java
│   │   │       ├── FulfillmentStatus.java
│   │   │       ├── FulfillmentOverallStatus.java
│   │   │       └── TrackingStatus.java
│   │   │
│   │   ├── exception/                          # Exception Handling
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── ResourceNotFoundException.java
│   │   │   ├── BadRequestException.java
│   │   │   ├── DuplicateResourceException.java
│   │   │   └── ErrorResponse.java
│   │   │
│   │   ├── mapper/                             # MapStruct Mappers
│   │   │   ├── OrganizationMapper.java
│   │   │   ├── WebsiteMapper.java
│   │   │   ├── OrderMapper.java
│   │   │   ├── FulfillmentMapper.java
│   │   │   └── TrackingMapper.java
│   │   │
│   │   ├── repository/                         # Spring Data JPA Repositories
│   │   │   ├── OrganizationRepository.java
│   │   │   ├── WebsiteRepository.java
│   │   │   ├── OrderRepository.java
│   │   │   ├── FulfillmentRepository.java
│   │   │   └── TrackingRepository.java
│   │   │
│   │   └── service/                            # Business Logic Layer
│   │       ├── OrganizationService.java
│   │       ├── WebsiteService.java
│   │       ├── OrderService.java
│   │       ├── FulfillmentService.java
│   │       └── TrackingService.java
│   │
│   └── resources/
│       └── application.yml                     # Application configuration
│
└── test/
    ├── java/com/fenix/commerce/
    │   ├── CommercePlatformApplicationTests.java
    │   ├── controller/
    │   │   ├── OrganizationControllerTest.java
    │   │   └── OrderControllerTest.java
    │   └── service/
    │       └── OrganizationServiceTest.java
    │
    └── resources/
        └── application.yml                     # Test configuration
```

## Architecture

The application follows a layered architecture:

```
┌─────────────────────────────────────────────────────────────┐
│                      REST Controllers                        │
│         (Handle HTTP requests, validation, responses)        │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                       Service Layer                          │
│              (Business logic, transactions)                  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     Repository Layer                         │
│                (Data access, JPA queries)                    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                        Database                              │
│                    (MySQL / H2)                              │
└─────────────────────────────────────────────────────────────┘
```

## Status Enums

### Organization/Website Status
- `ACTIVE`, `INACTIVE`

### Platform Types
- `SHOPIFY`, `NETSUITE`, `CUSTOM`, `MAGENTO`, `OTHER`

### Order Status
- `CREATED`, `CANCELLED`, `CLOSED`

### Financial Status
- `UNKNOWN`, `PENDING`, `PAID`, `PARTIALLY_PAID`, `REFUNDED`, `PARTIALLY_REFUNDED`, `VOIDED`

### Fulfillment Overall Status
- `UNFULFILLED`, `PARTIAL`, `FULFILLED`, `CANCELLED`, `UNKNOWN`

### Fulfillment Status
- `CREATED`, `SHIPPED`, `DELIVERED`, `CANCELLED`, `FAILED`, `UNKNOWN`

### Tracking Status
- `LABEL_CREATED`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED`, `EXCEPTION`, `UNKNOWN`

## Error Handling

All errors return a consistent JSON structure:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Organization not found with id: 123",
  "path": "/organizations/123"
}
```

Validation errors include field-level details:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Request validation failed",
  "path": "/organizations",
  "fieldErrors": [
    {
      "field": "name",
      "message": "Name is required"
    }
  ]
}
```

## License

This project is part of a coding challenge assessment.
