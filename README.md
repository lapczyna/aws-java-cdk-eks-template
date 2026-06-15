# Spring Boot REST API Template

A clean, minimal Spring Boot 3 REST API template using Java 21 and Maven.

## Project Structure

```
src/
├── main/
│   ├── java/com/example/template/
│   │   ├── TemplateApplication.java       # Entry point
│   │   ├── controller/
│   │   │   ├── HealthController.java      # GET /api/health
│   │   │   └── ItemController.java        # CRUD endpoints for items
│   │   ├── service/
│   │   │   ├── ItemService.java           # Service interface
│   │   │   └── ItemServiceImpl.java       # In-memory implementation
│   │   ├── model/
│   │   │   └── Item.java                  # Domain model
│   │   ├── dto/
│   │   │   ├── CreateItemRequest.java     # POST request body with validation
│   │   │   ├── ItemResponse.java          # Item response body
│   │   │   ├── HealthResponse.java        # Health response body
│   │   │   └── ErrorResponse.java         # Structured error body
│   │   └── exception/
│   │       ├── ItemNotFoundException.java # Domain exception
│   │       └── GlobalExceptionHandler.java# @RestControllerAdvice
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/example/template/
        ├── controller/
        │   ├── HealthControllerTest.java
        │   └── ItemControllerTest.java    # MockMvc tests
        └── service/
            └── ItemServiceTest.java       # Unit tests
```

## Prerequisites

- Java 21
- Maven 3.9+

## Run Locally

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

## Run Tests

```bash
mvn test
```

## API Endpoints

### Health

```bash
curl http://localhost:8080/api/health
```

```json
{ "status": "UP", "version": "1.0.0" }
```

### List all items

```bash
curl http://localhost:8080/api/items
```

```json
[
  { "id": 1, "name": "Widget", "description": "A useful widget", "price": 9.99 },
  { "id": 2, "name": "Gadget", "description": "A handy gadget", "price": 24.99 },
  { "id": 3, "name": "Doohickey", "description": "A mysterious doohickey", "price": 4.99 }
]
```

### Get item by ID

```bash
curl http://localhost:8080/api/items/1
```

```json
{ "id": 1, "name": "Widget", "description": "A useful widget", "price": 9.99 }
```

### Create an item

```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{"name": "Thingamajig", "description": "A new thing", "price": 12.50}'
```

```json
{ "id": 4, "name": "Thingamajig", "description": "A new thing", "price": 12.5 }
```

### Validation error example

```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{"name": "", "price": -1}'
```

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/items",
  "timestamp": "2024-01-01T00:00:00Z",
  "fieldErrors": {
    "name": "Name is required",
    "price": "Price must be positive"
  }
}
```

## CI/CD

GitHub Actions runs on every push and pull request to `main`. See `.github/workflows/ci.yml`.
