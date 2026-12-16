# Stock API

A REST API for managing a small shop's stock, built with Java and Spring Boot.
It handles products, sales, deliveries and a history of every stock movement,
with clear error responses and transactions that keep stock and history in step.

This is the third version of the same project, each one built on the last:

1. **[stock_system_oop](https://github.com/RSmithCoding/stock_system_oop):** the original Python console app
2. **[stock-system-java](https://github.com/RSmithCoding/stock-system-java):** rewritten in Java, then given a SQLite database using JDBC
3. **stock-api** (this repo): the same design as a Spring Boot REST API

## Project roadmap

- [x] **Phase 1: Java console app** (in stock-system-java)
- [x] **Phase 2: Database with JDBC** (in stock-system-java)
- [x] **Phase 3: Spring Boot REST API.** Endpoints, JPA, error handling and transactions.
- [ ] **Phase 4: Polish.** Request validation, unit tests with JUnit, and a PostgreSQL database.

## Built with

- Java 25
- Spring Boot 4.2 (Spring Web, Spring Data JPA)
- H2 database (in-memory)
- Maven
- Postman, for testing the endpoints

## Getting started

You need JDK 25. Maven is included through the Maven wrapper, so you don't
need to install it.

```
git clone https://github.com/RSmithCoding/stock-api.git
cd stock-api
./mvnw spring-boot:run
```

Or open the project in IntelliJ IDEA and run `StockApiApplication`.

The API runs at `http://localhost:8080`. It starts with three products
(pens, notebooks and staplers). The database is in memory, so all changes
are reset when the app restarts.

To look inside the database, open `http://localhost:8080/h2-console` and log
in with JDBC URL `jdbc:h2:mem:stockdb`, user `sa` and an empty password.

## Endpoints

### Products

| Method | Endpoint | What it does |
|---|---|---|
| GET | `/products` | List all products |
| GET | `/products/{name}` | Get one product |
| GET | `/products/low-stock` | List products at or below their reorder level |
| GET | `/products/total-value` | Total value of all stock |
| POST | `/products` | Add a new product (returns **201 Created**) |
| POST | `/products/{name}/sell` | Sell stock, which records a `sale` in the history |
| POST | `/products/{name}/receive` | Receive a delivery, which records a `delivery` in the history |

### History

| Method | Endpoint | What it does |
|---|---|---|
| GET | `/history` | Every sale and delivery |
| GET | `/history?status=sale` | Only sales (or `status=delivery` for deliveries) |
| GET | `/history/total` | Total value of all history, or `?status=sale` for one type |

### Examples

**Sell 30 pens**
```
POST /products/notebooks/sell
Content-Type: application/json

{ "quantity": 30 }
```
This returns the updated product:
```json
{ "id": 1, "name": "pens", "price": 0.8, "quantity": 20, "reorder": 20 }
```

**Add a product**
```
POST /products
Content-Type: application/json

{ "name": "pencils", "price": 0.50, "quantity": 100, "reorder": 15 }
```

### Errors

Errors return a status code and a JSON message, for example:
```json
{ "error": "Product with name glue not found" }
```

| Status | When |
|---|---|
| **404 Not Found** | The product doesn't exist |
| **400 Bad Request** | Not enough stock to sell, or a quantity of zero or less |
| **409 Conflict** | Adding a product whose name already exists |

### Postman collection

A Postman collection with every endpoint is in the
[`postman`](postman/) folder. In Postman, use **Import** and select the JSON
file to try them all.

## How it's designed

The code is split into layers, and each class has one job:

```
ProductController ──▶ StockService ──▶ ProductRepository ──▶ database
                           │
                           ▼ (records each sale and delivery)
HistoryController ──▶ HistoryService ──▶ HistoryRepository ──▶ database
```

| Layer | Classes | Job |
|---|---|---|
| **Controllers** | `ProductController`, `HistoryController` | Receive requests and return JSON. No business logic. |
| **Services** | `StockService`, `HistoryService` | Business rules: stock checks, low-stock list, recording and totalling history |
| **Repositories** | `ProductRepository`, `HistoryRepository` | Database access through Spring Data JPA. Each is used only by its own service. |
| **Entities** | `Product`, `HistoryItem` | One row of data each, mapped to a database table with `@Entity` |
| **Request records** | `QuantityRequest`, `AddProductRequest` | The shape of the JSON a request can send |
| **Errors** | `GlobalExceptionHandler`, `ErrorResponse` and four exception classes | Turn each kind of problem into the right status code and message |
| **Startup** | `Starter` | Adds the starter products when the product table is empty |

**Transactions:** `sellProduct` and `receiveProduct` are `@Transactional`.
Updating the stock and recording the history either both succeed or both
fail, so the two can never get out of step.

## Project structure

```
stock-api/
├── pom.xml                          # Maven build and dependencies
├── postman/                         # Postman collection for testing
└── src/main/
    ├── java/com/rsmithcoding/stock_api/
    │   ├── StockApiApplication.java # Starts the app
    │   ├── ProductController.java   # /products endpoints
    │   ├── HistoryController.java   # /history endpoints
    │   ├── StockService.java        # Stock rules
    │   ├── HistoryService.java      # History rules
    │   ├── ProductRepository.java
    │   ├── HistoryRepository.java
    │   ├── Product.java             # Entity
    │   ├── HistoryItem.java         # Entity
    │   ├── QuantityRequest.java     # Request body for sell and receive
    │   ├── AddProductRequest.java   # Request body for adding a product
    │   ├── ErrorResponse.java       # Error reply body
    │   ├── GlobalExceptionHandler.java
    │   ├── ProductNotFoundException.java
    │   ├── InsufficientStockException.java
    │   ├── InvalidQuantityException.java
    │   ├── DuplicateProductException.java
    │   └── Starter.java             # Starter data
    └── resources/
        └── application.properties   # Database and H2 console settings
```

## What I learned

Coming from the JDBC version, I saw how much of that hand-written work Spring
does for me, and what it's doing underneath:

- **REST APIs:** endpoints, HTTP methods (GET for reading, POST for
  changing data), path variables, query parameters and JSON request bodies
- **Spring Boot basics:** annotations, and how Spring creates objects and
  passes them into constructors (**dependency injection**)
- **Layered design:** controller → service → repository → entity, with each
  repository used only by its own service
- **Spring Data JPA:** entities created as tables automatically, and
  repositories as interfaces, with queries like `findByName` and
  `findByStatus` generated from the method name
- **`Optional`** and `orElseThrow` in place of returning `null`
- **Records** for request and response bodies
- **Custom exceptions** and a **global exception handler** returning
  `ResponseEntity` with the right status codes
- **Transactions** with `@Transactional`
- **Maven** for dependencies and building
- **Testing APIs with Postman** and curl
- **Git:** keeping each stage of a project in its own repository and linking them

## What's next (phase 4)

- Validation on request bodies (`@Valid`, `@Positive`, `@NotBlank`), for example
  to reject negative prices when adding a product
- Unit and integration tests with JUnit
- Switching from H2 to PostgreSQL, with the password kept out of the repository
- `BigDecimal` for prices instead of `double`
