# Bookstore API Technical Documentation (HLD + LLD)

## 1. Document Goal

Provide complete technical view of current implementation:
- High-Level Design (HLD)
- Low-Level Design (LLD)
- Integration points and contracts
- Runtime/deployment topology
- Project structure

This document describes as-built behavior in repository.

## 2. High-Level Design (HLD)

### 2.1 System Overview

Bookstore API is a single Java 11 service exposing REST endpoints for inventory management.
Application runs on embedded Grizzly/Jersey server and persists data in MongoDB.

Main capabilities:
- Health endpoint
- List books (optional category filter)
- Get single book (id or title)
- Create book
- Update quantity and active status

### 2.2 Architecture Style

Layered monolith (single deployable unit):
- API/Controller layer: HTTP transport and request validation
- Service layer: business logic and persistence orchestration
- Model/DTO layer: request/response and domain data objects
- Data layer: MongoDB books collection accessed via Mongo Java driver

### 2.3 Runtime Components

```mermaid
flowchart LR
    Client[API Client] -->|HTTP JSON| App[Bookstore API\nJersey + Grizzly]
    App -->|Mongo Driver Sync| Mongo[(MongoDB 7.0)]
    App -->|OpenAPI JSON| Spec[/api/openapi.json]
```

### 2.4 Request Path Summary

Base URL:
- http://localhost:8080/api

Primary routes:
- GET /books/health
- GET /books
- GET /books/single
- POST /books
- PUT /books

## 3. Low-Level Design (LLD)

### 3.1 Bootstrapping and Server Setup

Entry point class:
- com.bookstore.BookstoreApp

Startup behavior:
- Creates ResourceConfig
- Registers JSON-B feature
- Registers BookController
- Registers OpenAPI resource
- Starts Grizzly HTTP server at 0.0.0.0:8080/api/

Important implementation constraints:
- Base URI hardcoded
- No graceful shutdown hook

### 3.2 API Layer

Controller class:
- com.bookstore.controller.BookController

Responsibilities:
- Expose REST endpoints
- Perform minimal null checks for required fields
- Delegate to BookService
- Return JAX-RS Response objects

Endpoint behavior summary:

1) GET /books/health
- Returns HTTP 200

2) GET /books?category={name}
- Calls BookService.getBookList(category)
- Returns HTTP 200 + array of Book

3) GET /books/single?id={id}&name={name}&author={author}
- If author provided, throws RuntimeException (not implemented)
- Else calls BookService.getBook(id, name)
- Returns HTTP 200 + Book or null

4) POST /books
- Requires title != null in controller check
- Calls BookService.upsertBook(id=null, ...)
- Returns HTTP 201 + created Book
- If title null, returns HTTP 404

5) PUT /books
- Requires id != null in controller check
- Calls BookService.upsertBook(id=provided, update fields only)
- Returns HTTP 201 + updated Book
- If id null, returns HTTP 404

### 3.3 Service Layer

Service class:
- com.bookstore.service.BookService

Internal constants:
- mongoUri = mongodb://mongodb:27017
- databaseName = bookstore
- collectionName = books

Core methods:

1) getBookList(String category)
- If category matches static category names, filter by mapped categoryId
- If category unknown or null, return full list

2) listBooks()
- Opens Mongo client per call
- Reads all docs from books collection
- Maps Document -> Book
- Applies defaults for missing quantity/categoryId
- Closes client

3) upsertBook(...)
- If id null: create flow
  - Generates new ObjectId
  - Maps fields to Mongo Document
  - Inserts into books collection
- If id present: update flow
  - If active == false, inactiveDate forced to current Date
  - Updates quantity, active, inactiveDate only

4) validateCategory(String category)
- Matches input name against static categories
- Returns Category or null

5) getBook(String id, String name)
- Optional title lookup
- Optional id lookup (intended precedence)
- Returns first match or null

Known technical caveat:
- id comparison uses reference equality for String in current implementation.

### 3.4 Data Models and DTOs

Domain model:
- com.bookstore.model.Book
  - id, title, author, categoryId, quantity, description, language, active, inactiveDate, publisher, publisherDate

Master data model:
- com.bookstore.model.Category
  - Static category list in code:
    - Fiction (1)
    - Non-Fiction (2)
    - Science (3)
    - Biography (4)
    - Children (5)
    - Programming (6)

Request DTOs:
- com.bookstore.controller.CreateBookDTO
  - create payload fields, active default true
- com.bookstore.controller.UpdateBookDTO
  - update payload: id, quantity, active

### 3.5 Detailed Sequence Flows

Create Book flow:

```mermaid
sequenceDiagram
    participant C as Client
    participant BC as BookController
    participant BS as BookService
    participant M as MongoDB

    C->>BC: POST /api/books (CreateBookDTO)
    BC->>BC: Validate title != null
    BC->>BS: upsertBook(null, ...)
    BS->>BS: Build Book + map category name->id
    BS->>M: insertOne(document)
    M-->>BS: insert ack
    BS-->>BC: Book
    BC-->>C: 201 Created + Book JSON
```

Update Book flow:

```mermaid
sequenceDiagram
    participant C as Client
    participant BC as BookController
    participant BS as BookService
    participant M as MongoDB

    C->>BC: PUT /api/books (UpdateBookDTO)
    BC->>BC: Validate id != null
    BC->>BS: upsertBook(id, quantity, active)
    BS->>BS: If active=false set inactiveDate=now
    BS->>M: updateOne($set quantity, active, inactiveDate)
    M-->>BS: update result
    BS-->>BC: Book
    BC-->>C: 201 Created + Book JSON
```

## 4. Integrations

### 4.1 MongoDB Integration

Integration type:
- Synchronous MongoDB Java Driver (mongodb-driver-sync)

Connection:
- mongodb://mongodb:27017

Database/collections:
- database: bookstore
- main collection: books
- init script creates categories collection

Initialization script:
- mongo-init/01-init-bookstore.js

Seed behavior:
- Creates categories collection
- Inserts six category documents
- Creates unique index on categories.id

Important note:
- Runtime category validation uses static Java list, not categories collection query.

### 4.2 OpenAPI Integration

Framework pieces:
- swagger-core-jakarta
- swagger-jaxrs2-jakarta

Sources:
- Annotation-driven endpoint metadata in controller/model classes
- Static spec file at documentation/openapi.yaml

Runtime exposure:
- /api/openapi.json via OpenApiResource registration

### 4.3 Container Integration

Dockerfile:
- Multi-stage build
  - Build stage: maven:3.8.6-eclipse-temurin-11
  - Runtime stage: eclipse-temurin:11-jre-jammy
- Produces shaded fat JAR and runs java -jar app.jar

Docker Compose topology:
- api service
  - Builds from local Dockerfile
  - Exposes 8080
  - Depends on mongodb
- mongodb service
  - Image mongo:7.0
  - Exposes 27017
  - Mounts init script + persistent volume

Network/volume:
- bridge network: bookstore-network
- volume: mongodb-data

## 5. Build, Packaging, and Test Architecture

Build system:
- Maven single-module project

Packaging:
- artifact: bookstore-java-0.1.0-SNAPSHOT.jar
- maven-shade-plugin sets main class to com.bookstore.BookstoreApp

Quality/test tools:
- JUnit 5
- Mockito
- JaCoCo (prepare-agent + verify report)

Current automated test scope:
- Unit test focused on createBook controller happy path

## 6. Project Structure

```text
book-store-hackathon/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.MD
├── plan.md
├── COMPANY_GUIDELINES.md
├── skills-lock.json
├── documentation/
│   ├── openapi.yaml
│   ├── FUNCTIONAL_BUSINESS_RULES.md
│   └── TECHNICAL_HLD_LLD.md
├── mongo-init/
│   └── 01-init-bookstore.js
└── src/
    ├── main/
    │   └── java/com/bookstore/
    │       ├── BookstoreApp.java
    │       ├── controller/
    │       │   ├── BookController.java
    │       │   ├── CreateBookDTO.java
    │       │   └── UpdateBookDTO.java
    │       ├── model/
    │       │   ├── Book.java
    │       │   └── Category.java
    │       └── service/
    │           └── BookService.java
    └── test/
        └── java/com/bookstore/controller/
            └── BookControllerTest.java
```

## 7. Non-Functional Characteristics and Constraints

- Java version target/source: 11
- Stateless API process
- No authentication/authorization
- No centralized config abstraction (key runtime values hardcoded)
- Direct driver usage without repository abstraction
- Per-method Mongo client creation/close pattern

## 8. Risks and Technical Debt (Current State)

- Error code semantics not REST-conventional in some flows (404/500 usage).
- Unsupported author filter throws runtime exception.
- Id lookup uses reference equality in service logic.
- Category source of truth split (static code list vs seeded DB collection).
- Minimal automated tests beyond one happy-path controller test.

## 9. Source References

- pom.xml
- Dockerfile
- docker-compose.yml
- src/main/java/com/bookstore/BookstoreApp.java
- src/main/java/com/bookstore/controller/BookController.java
- src/main/java/com/bookstore/controller/CreateBookDTO.java
- src/main/java/com/bookstore/controller/UpdateBookDTO.java
- src/main/java/com/bookstore/model/Book.java
- src/main/java/com/bookstore/model/Category.java
- src/main/java/com/bookstore/service/BookService.java
- src/test/java/com/bookstore/controller/BookControllerTest.java
- documentation/openapi.yaml
- mongo-init/01-init-bookstore.js
