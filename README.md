# Stock API

A REST API for managing a small shop's stock, built with Java, Spring Boot and
PostgreSQL. It handles products, sales, deliveries and a history of every
stock movement, with request validation, clear error responses, exact money
values and transactions that keep stock and history in step. It's covered by
unit, web-layer and integration tests.

This is the third version of the same project, each one built on the last:

1. **[stock_system_oop](https://github.com/RSmithCoding/stock_system_oop):** the original Python console app
2. **[stock-system-java](https://github.com/RSmithCoding/stock-system-java):** rewritten in Java, then given a SQLite database using JDBC
3. **stock-api** (this repo): the same design as a Spring Boot REST API on PostgreSQL

## Project roadmap

- [x] **Phase 1: Java console app** (in stock-system-java)
- [x] **Phase 2: Database with JDBC** (in stock-system-java)
- [x] **Phase 3: Spring Boot REST API.** Endpoints, JPA, error handling and transactions.
- [x] **Phase 4: Polish.** Request validation, `BigDecimal` for money, JUnit and Mockito tests, and PostgreSQL.

## Built with

- Java 25
- Spring Boot 4.2 (Spring Web, Spring Data JPA, Validation)
- PostgreSQL
- H2 (in-memory, for tests)
- JUnit 5 and Mockito
- Maven
- Postman

## Getting started

### 1. Set up PostgreSQL

You need PostgreSQL running locally. On a Mac,
[Postgres.app](https://postgresapp.com) is the simplest option.

Create the database and a user in `psql`:

```sql
CREATE DATABASE stockdb;
CREATE USER stockuser WITH PASSWORD 'choose-a-password';
GRANT ALL PRIVILEGES ON DATABASE stockdb TO stockuser;
\c stockdb
GRANT ALL ON SCHEMA public TO stockuser;
```

### 2. Set the password

The password is read from an environment variable, so it's never stored in
the repository:

```
export DB_PASSWORD=choose-a-password
```

In IntelliJ, add `DB_PASSWORD` under **Run → Edit Configurations →
Environment variables** for `StockApiApplication` instead.

### 3. Run it

You need JDK 25. Maven is included through the Maven wrapper.

```
git clone https://github.com/RSmithCoding/stock-api.git
cd stock-api
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`. On the first run, Spring creates the
tables and adds three starter products (pens, notebooks and staplers). Data is
kept between restarts.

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

**Sell 6 notebooks**
```
POST /products/notebooks/sell
Content-Type: application/json

{ "quantity": 6 }
```
This returns the updated product:
```json
{ "id": 2, "name": "notebooks", "price": 2.50, "quantity": 9, "reorder": 10 }
```

**Add a product**
```
POST /products
Content-Type: application/json

{ "name": "rulers", "price": 1.20, "quantity": 30, "reorder": 10 }
```

### Validation and errors

Request bodies are checked before they reach the business logic. Names can't
be blank, prices are required and must be above 0, and quantities must be
above 0 (or 0 or more for a new product's starting stock).

Errors return a status code and a JSON message, for example:
```json
{ "error": "Price must be greater than 0" }
```

| Status | When |
|---|---|
| **400 Bad Request** | Invalid request data, broken JSON, or not enough stock to sell |
| **404 Not Found** | The product doesn't exist |
| **409 Conflict** | Adding a product whose name already exists |

### Postman collection

A Postman collection with every endpoint is in the [`postman`](postman/)
folder. In Postman, use **Import** and select the JSON file.

## Testing

```
./mvnw test
```

Tests use an in-memory H2 database (see `src/test/resources/application.properties`),
so they don't need PostgreSQL or a password.

| Test class | Type | What it covers |
|---|---|---|
| `ProductTest` | Unit | Stock checks, low-stock level and stock value, including edge cases such as selling the exact amount in stock |
| `StockServiceTest` | Unit, with Mockito | Business rules with mocked repositories: refused sales save nothing, successful sales and deliveries update stock and record history, duplicates are rejected |
| `ProductControllerTest` | Web layer, with MockMvc | Endpoints, JSON, validation and error handling: 400 for invalid data, 404 for missing products, 200 for a sale and 201 for a new product |
| `StockApiApplicationTests` | Integration | The whole application starts and connects to a database |

## How it's designed

The code is split into layers, and each class has one job:

```
ProductController ──▶ StockService ──▶ ProductRepository ──▶ PostgreSQL
                           │
                           ▼ (records each sale and delivery)
HistoryController ──▶ HistoryService ──▶ HistoryRepository ──▶ PostgreSQL
```

| Layer | Classes | Job |
|---|---|---|
| **Controllers** | `ProductController`, `HistoryController` | Receive requests, validate them with `@Valid`, and return JSON. No business logic. |
| **Services** | `StockService`, `HistoryService` | Business rules: stock checks, the low-stock list, recording and totalling history |
| **Repositories** | `ProductRepository`, `HistoryRepository` | Database access through Spring Data JPA. Each is used only by its own service. |
| **Entities** | `Product`, `HistoryItem` | One row of data each, mapped to a database table |
| **Request records** | `QuantityRequest`, `AddProductRequest` | The shape of the JSON a request can send, with validation rules |
| **Errors** | `GlobalExceptionHandler`, `ErrorResponse` and three exception classes | Turn each kind of problem into the right status code and message |
| **Startup** | `Starter` | Adds the starter products when the product table is empty |

**Design points:**
- **Transactions:** `sellProduct` and `receiveProduct` are `@Transactional`,
  so updating the stock and recording the history either both succeed or
  both fail.
- **Exact money:** prices and totals use `BigDecimal` rather than `double`,
  so there are no rounding errors.
- **Dependency injection:** every class receives what it needs through its
  constructor, which is also what makes the service easy to test with mocks.
- **No secrets in the repo:** the database password comes from an
  environment variable.

## Project structure

```
stock-api/
├── pom.xml
├── postman/                            # Postman collection
└── src/
    ├── main/
    │   ├── java/com/rsmithcoding/stock_api/
    │   │   ├── StockApiApplication.java
    │   │   ├── ProductController.java
    │   │   ├── HistoryController.java
    │   │   ├── StockService.java
    │   │   ├── HistoryService.java
    │   │   ├── ProductRepository.java
    │   │   ├── HistoryRepository.java
    │   │   ├── Product.java
    │   │   ├── HistoryItem.java
    │   │   ├── QuantityRequest.java
    │   │   ├── AddProductRequest.java
    │   │   ├── ErrorResponse.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   ├── ProductNotFoundException.java
    │   │   ├── InsufficientStockException.java
    │   │   ├── DuplicateProductException.java
    │   │   └── Starter.java
    │   └── resources/
    │       └── application.properties  # PostgreSQL settings
    └── test/
        ├── java/com/rsmithcoding/stock_api/
        │   ├── ProductTest.java
        │   ├── StockServiceTest.java
        │   ├── ProductControllerTest.java
        │   └── StockApiApplicationTests.java
        └── resources/
            └── application.properties  # H2 settings for tests
```

## What I learned

Coming from the JDBC version, I saw how much of that hand-written work Spring
does for me, and what it's doing underneath:

- **REST APIs:** endpoints, HTTP methods, path variables, query parameters,
  JSON request bodies and HTTP status codes
- **Spring Boot:** annotations, and **dependency injection** through constructors
- **Layered design:** controller → service → repository → entity
- **Spring Data JPA:** entities mapped to tables, and repositories whose
  queries are generated from method names
- **`Optional`** and `orElseThrow` in place of returning `null`
- **Records** for request and response bodies
- **Bean Validation** (`@Valid`, `@NotBlank`, `@NotNull`, `@Positive`)
- **Custom exceptions** and a **global exception handler**
- **Transactions** with `@Transactional`
- **`BigDecimal`** for money, and why `double` isn't suitable
- **Testing:** JUnit unit tests, Mockito mocks and verification, MockMvc
  web-layer tests, and why tests come before larger changes
- **PostgreSQL:** creating a database and user, connecting Spring to it, and
  keeping the password out of the repository
- **Tools:** Maven, Postman, and Git

## Possible next steps

- API documentation with Swagger / OpenAPI
- Running the tests automatically on every push with GitHub Actions
- Docker, so the app and database start with one command
