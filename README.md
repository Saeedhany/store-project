# Store Management API

A RESTful store management backend built with Spring Boot. The application manages categories, suppliers, and products, including inventory operations such as selling and restocking.

This README is also a project handover and study guide. It explains the implemented features, the important design decisions, the exception handling flow, and the parts the team should understand before presenting or discussing the project.

## 1. Tech Stack

- Java 21
- Spring Boot 4.1.2
- Spring Web MVC
- Spring Data JPA / Hibernate
- PostgreSQL 17
- Jakarta Bean Validation
- Lombok
- Springdoc OpenAPI / Swagger UI
- Maven
- Docker Compose

## 2. Project Features

### Category management
- Create, retrieve, update, and delete categories.
- Retrieve the products belonging to a category.
- Category responses include the number of products and the total inventory value.

### Supplier management
- Create, retrieve, update, and delete suppliers.
- Retrieve the products belonging to a supplier.

### Product management
- Create, retrieve, update, and delete products.
- Every product must reference an existing category and supplier.
- Product names are checked for duplicates without case sensitivity in the service layer.

### Inventory operations
- Sell a quantity of a product.
- Restock a product.
- Selling more units than the available stock is rejected.

## 3. Domain Model and Relationships

The project has three main entities:

- `Category`
- `Supplier`
- `Product`

The relationships are:

```text
Category  1 -------- * Product
Supplier  1 -------- * Product
```

In other words:

- One category can have many products; each product belongs to exactly one category.
- One supplier can supply many products; each product references exactly one supplier.

The owning side of both relationships is `Product`:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "category_id", nullable = false)
private Category category;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "supplier_id", nullable = false)
private Supplier supplier;
```

This is a unidirectional mapping: the Product entity knows its Category and Supplier. Category and Supplier do not hold collections of products. This is intentional and sufficient for the current use cases because products can be queried through repository methods such as `findByCategoryId` and `findBySupplierId`.

The database enforces the same relationships using non-null foreign keys:

- `products.category_id -> categories.id`
- `products.supplier_id -> suppliers.id`

There is no cascade delete. A category or supplier that is still referenced by products must not be deleted.

**Files to review:** `model/Category.java`, `model/Supplier.java`, `model/Product.java`, `repository/ProductRepository.java`, and `src/main/resources/schema.sql`.

## 4. API Endpoints

Base URL: `http://localhost:8080`

### Categories

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/categories` | List all categories |
| GET | `/api/categories/{id}` | Get one category |
| POST | `/api/categories` | Create a category |
| PUT | `/api/categories/{id}` | Update a category |
| DELETE | `/api/categories/{id}` | Delete a category |
| GET | `/api/categories/{id}/products` | List products in a category |

### Suppliers

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/suppliers` | List all suppliers |
| GET | `/api/suppliers/{id}` | Get one supplier |
| POST | `/api/suppliers` | Create a supplier |
| PUT | `/api/suppliers/{id}` | Update a supplier |
| DELETE | `/api/suppliers/{id}` | Delete a supplier |
| GET | `/api/suppliers/{id}/products` | List products supplied by a supplier |

### Products

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get one product |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |
| POST | `/api/products/{id}/sell` | Sell product units |
| POST | `/api/products/{id}/restock` | Add units to stock |

Successful create requests return `201 Created`. Successful delete requests return `204 No Content`.

## 5. Request Validation

Request DTOs use Jakarta Bean Validation annotations. Controllers trigger validation using `@Valid`.

### Category request
- Name is required and cannot be blank.
- Name must not exceed 60 characters.

### Supplier request
- Name is required and cannot be blank; maximum 255 characters.
- Phone is optional; maximum 20 characters.
- City is required and cannot be blank; maximum 60 characters.

### Product request
- Name is required and cannot be blank; maximum 255 characters.
- Price is required and must be greater than zero.
- Stock is required and must be zero or greater.
- `categoryId` and `supplierId` are required.

### Quantity request
- Quantity is required.
- Quantity must be at least 1 and at most 1000.

Validation errors return **400 Bad Request**. The response includes a `fields` map containing the invalid field names and their validation messages.

## 6. Business Rules

The service layer is responsible for enforcing business rules:

1. Category, supplier, and product names must be unique. Duplicate checks in the service layer are case-insensitive.
2. A product can only be created or updated using existing category and supplier IDs.
3. Selling cannot reduce stock below zero.
4. A category cannot be deleted while products reference it.
5. A supplier cannot be deleted while products reference it.
6. Product price changes are intended to be limited to 50% per update. **See the known issue in Section 10 before relying on this rule.**

The category response also calculates:
- `productCount`: number of products in that category.
- `inventoryValue`: sum of each product's price multiplied by its stock.

## 7. Exception Handling

All API exception responses are centralized in `GlobalExceptionHandler`, annotated with `@RestControllerAdvice`. This keeps error handling out of individual controllers and provides a consistent response structure.

### Custom exceptions

| Exception | When it is thrown | HTTP status |
| --- | --- | --- |
| `ResourceNotFoundException` | Requested product, category, supplier, or referenced entity does not exist | 404 Not Found |
| `DuplicateResourceException` | A category, supplier, or product name already exists | 409 Conflict |
| `BusinessRuleException` | A business rule is violated, such as overselling or an invalid price change | 409 Conflict |
| `RelatedResourceException` | Attempting to delete a category or supplier that is still referenced by products | 409 Conflict |

### Framework exceptions handled centrally

| Exception | Situation | HTTP status |
| --- | --- | --- |
| `MethodArgumentNotValidException` | DTO validation fails | 400 Bad Request |
| `HttpMessageNotReadableException` | Request body contains invalid or unreadable JSON | 400 Bad Request |
| `MethodArgumentTypeMismatchException` | A path/query parameter cannot be converted to the required type | 400 Bad Request |
| `DataIntegrityViolationException` | Database integrity constraint is violated | 409 Conflict |
| Other `RuntimeException` | Unexpected runtime failure | 500 Internal Server Error |

The common error response DTO contains:

- `status`: numeric HTTP status.
- `error`: HTTP reason phrase.
- `message`: readable error description.
- `fields`: validation details when applicable; otherwise null.
- `timestamp`: time at which the response was created.

Example validation response shape:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "some fields are invalid",
  "fields": {
    "price": "price must be greater than zero",
    "name": "name is required"
  },
  "timestamp": "2026-12-14T12:00:00"
}
```

**Important files to study:** the four custom exception classes, `dtos/ErrorResponseDto.java`, and `exception/GlobalExceptionHandler.java`.

## 8. Project Structure and Responsibilities

The code is separated into layers:

- **controller**: defines REST endpoints, receives request DTOs, triggers validation, and returns HTTP responses.
- **service**: contains application logic and business rules. Service interfaces define operations; their implementations perform the work.
- **repository**: uses Spring Data JPA to access the database.
- **model**: contains JPA entities and database mappings.
- **dtos**: defines request and response data structures. DTOs prevent the API from exposing entities directly.
- **exception**: contains custom exceptions and the global exception handler.
- **resources/schema.sql**: creates the database tables, constraints, and initial sample rows.

When tracing a request, follow this flow:

```text
HTTP Request
    |
    v
Controller  -- validates request DTO
    |
    v
Service     -- checks business rules and coordinates work
    |
    v
Repository  -- reads/writes through JPA
    |
    v
PostgreSQL
```

If an exception is thrown, it is handled centrally by `GlobalExceptionHandler` and converted into an HTTP error response.

The service implementations use `@Transactional` for write operations and class-level `@Transactional(readOnly = true)` for read-oriented operations.

## 9. Setup and Running the Project

### Prerequisites
- Java 21
- Maven
- Docker Desktop or Docker Engine with Docker Compose

### Step 1: Start PostgreSQL

From the project root:

```bash
docker compose up -d
docker compose ps
```

Wait until the database container is healthy. PostgreSQL is exposed on `localhost:5432`.

Default local credentials:

| Setting | Value |
| --- | --- |
| Database | `store` |
| Username | `postgres` |
| Password | `postgres` |
| Port | `5432` |

These values can be overridden using a root-level `.env` file. If database credentials or the database name are changed, the Spring datasource environment variables must match.

### Step 2: Start the application

```bash
mvn spring-boot:run
```

The default datasource URL is:

```text
jdbc:postgresql://localhost:5432/store
```

Swagger UI:

http://localhost:8080/swagger-ui/index.html

### Step 3: Load the additional sample dataset

Docker Compose mounts `src/main/resources/schema.sql` as a PostgreSQL initialization script. It runs only when the database data directory is first initialized.

The repository also contains `scripts/seed.sql`, which adds the sample records used by the HTTP request scenarios (Monitors, Keyboards, Cairo Office Supplies, Alex Tech Store, and their products). Run it after the database is up:

**Linux / macOS / Git Bash / Command Prompt:**

```bash
docker compose exec -T db psql -U postgres -d store < scripts/seed.sql
```

**PowerShell:**

```powershell
Get-Content .\scripts\seed.sql | docker compose exec -T db psql -U postgres -d store
```

The seed script uses conflict handling so it can be run again without inserting duplicate names.

### Step 4: Try the API

Use `requests/store.http` with the IntelliJ HTTP Client, or import the requests into Postman. The request collection covers CRUD operations, inventory actions, validation errors, missing resources, duplicates, business-rule conflicts, and related-resource deletion.

### Database lifecycle commands

Stop containers without deleting database data:

```bash
docker compose down
```

Stop containers and delete the database volume (this permanently deletes local database data):

```bash
docker compose down -v
```

Do not use `down -v` unless you intentionally want a fresh database.

## 10. Important Review Points / Known Issue

Before presenting or relying on the price-change rule, review `ProductServiceImpl.update()`.

The current condition is:

```java
if (newPrice * 2 < oldPrice || newPrice > oldPrice * 2)
```

The second comparison currently allows a price increase of up to 100%, even though the stated business rule is a maximum 50% increase or decrease.

For the intended symmetric 50% range, the comparison should be:

```java
if (newPrice * 2 < oldPrice || newPrice * 2 > oldPrice * 3)
```

This should be corrected and manually verified with boundary cases before considering the price rule complete.

Other useful points to understand during review:

- The JPA relationship is unidirectional; do not assume Category or Supplier has a `products` collection.
- `FetchType.LAZY` delays loading related entities until they are accessed.
- Service-level duplicate checks ignore case, while the database unique constraints are ordinary unique constraints and may be case-sensitive. Understand this distinction.
- `schema.sql` is an initialization script, not a migration system. Existing Docker volumes are not reinitialized when the file changes.
- The project currently relies on manual API verification; no automated test suite is included.

## 11. What the Team Should Study

Suggested review order:

1. **Entities and relationships** — understand the three entities, both many-to-one relationships, foreign keys, and why the mapping is unidirectional.
2. **DTOs and validation** — understand why requests use DTOs, what each validation annotation checks, and how `@Valid` activates validation.
3. **Controller / Service / Repository flow** — be able to trace one create request from the HTTP endpoint to the database and back.
4. **Business rules** — understand duplicate checks, stock updates, price limits, and restrictions on deleting referenced records.
5. **Custom exceptions and global handling** — know where each custom exception is thrown and how it becomes a 404 or 409 response.
6. **Transactions** — understand why write operations are transactional and why read operations are marked read-only.
7. **Database and Docker** — understand the schema, seed data, port mapping, persistent volume, and initialization behavior.
8. **Manual API verification** — run the requests and explain the expected status codes and response bodies.

A good way to prepare is to pick one endpoint from each resource, trace its full execution path, then explain one example of each custom exception and the HTTP response it produces.

## 12. Testing Notes

The repository includes a manual HTTP request collection at `requests/store.http`. Use it to verify normal CRUD behavior and error scenarios.

No automated tests are included in the current project. Manual testing should cover both successful requests and expected failures, especially the 400, 404, and 409 responses.
