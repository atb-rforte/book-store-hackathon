# Bookstore Functional Documentation - Business Rules

## 1. Purpose and Scope

This document describes current business behavior implemented by Bookstore API.
Audience: Product Owner, Business Manager, QA, and delivery teams.

Scope includes:
- Inventory management for books.
- Read/list/create/update flows.
- Validation and error behavior.
- Data semantics used by API and persistence.

Out of scope:
- User management and authentication.
- Pricing, ordering, checkout, or payments.
- Delete/archive endpoints.

## 2. Business Domain Summary

System manages catalog/inventory of books.
Book entity stores bibliographic metadata plus stock and lifecycle status.

Core user goals:
- View full inventory.
- Filter inventory by category.
- Retrieve one book by title or id.
- Add a new book.
- Update stock/status for existing book.

## 3. Master Data Rules

### 3.1 Category Master List

Only these category names are recognized by service logic:
- Fiction
- Non-Fiction
- Science
- Biography
- Children
- Programming

Mapping to numeric identifiers:
- Fiction -> 1
- Non-Fiction -> 2
- Science -> 3
- Biography -> 4
- Children -> 5
- Programming -> 6

Business meaning:
- Category is canonical by name in create requests.
- Stored record keeps numeric categoryId.

### 3.2 Category Matching

Category comparison is exact string match.
No normalization for case, spacing, or aliases.

## 4. Book Data Rules

Book attributes in business terms:
- id: unique technical identifier (Mongo ObjectId string).
- title: book title.
- author: author name.
- categoryId: category code from master data.
- quantity: available inventory units.
- description: free text summary.
- language: language label.
- active: inventory lifecycle flag.
- inactiveDate: date when marked inactive.
- publisher: publisher name.
- publisherDate: publication date.

Default and optional behavior:
- active defaults true in create DTO/model when omitted.
- quantity defaults to 0 when absent in stored document read.
- categoryId defaults to 0 when absent in stored document read.
- inactiveDate and publisherDate are optional.

## 5. Functional Process Rules by API Operation

Base path: /api

### 5.1 Health Check

Endpoint:
- GET /books/health

Rules:
- Always returns HTTP 200 when service process is running.
- No payload required.

### 5.2 List Books

Endpoint:
- GET /books

Query parameter:
- category (optional)

Rules:
- When category not provided: return all books.
- When category provided and matches master list exactly: return books with mapped categoryId.
- When category provided but not recognized: return all books (no filter).
- Response code is always HTTP 200 for normal execution path.

Business implications:
- Invalid category does not cause validation error.
- Consumers may assume filter applied, but unrecognized values silently broaden result set.

### 5.3 Get Single Book

Endpoint:
- GET /books/single

Query parameters:
- id (optional)
- name (optional)
- author (optional, not supported)

Rules:
- If author is provided, request throws runtime error; behavior maps to server error (HTTP 500).
- If name is provided, service searches by exact title equality.
- If id is provided, service attempts id-based lookup and this takes precedence over name by design.
- If nothing matches, response payload is null with HTTP 200.

Current behavior caveat:
- Id comparison uses reference equality for strings in service code.
- Practical effect: id lookup may fail even for identical text value.

Business implications:
- Retrieval by name is currently most reliable path.
- Author filter is documented but intentionally not delivered.

### 5.4 Create Book

Endpoint:
- POST /books

Payload:
- title required by controller logic (must be non-null).
- Other fields optional.

Rules:
- If title is null: return HTTP 404 and no create.
- If title is present: create new technical id and insert document.
- categoryId input expected as category name; converted to numeric id.
- active flag accepted from request, default true if omitted.
- Request-provided inactiveDate is accepted as-is on create.
- Returns HTTP 201 with created Book object.

Current behavior caveats:
- Empty title string passes controller check and is treated as valid create.
- Unknown category name may trigger runtime failure due to null category validation result.
- No duplicate prevention for same title/author.

Business implications:
- API validation is minimal.
- Data quality relies on upstream clients/process controls.

### 5.5 Update Book (Quantity + Status)

Endpoint:
- PUT /books

Payload:
- id required by controller logic.
- quantity and active are updateable business fields.

Rules:
- If id missing (null): return HTTP 404.
- If id present: execute update and return HTTP 201.
- Update path writes quantity, active, inactiveDate.
- If active set false in request, inactiveDate is forcibly set to current server timestamp.
- If active set true, inactiveDate remains request value (typically null).
- Title/author/category/description/language/publisher/publisherDate are not updateable in this endpoint.

Current behavior caveat:
- Update operation uses upsert-style return object but Mongo update target must exist to change stored data.

Business implications:
- Status transition to inactive is timestamped automatically.
- Endpoint is intentionally narrow: stock and lifecycle only.

## 6. Lifecycle Rules

Book lifecycle based on active field:
- active = true: available/active inventory item.
- active = false: inactive inventory item.

Transition rule:
- When active changes to false through update API, inactiveDate becomes now.

No explicit reactivation policy implemented:
- System permits active=true in update payload.
- No dedicated rule forcing cleanup or retention of prior inactiveDate.

## 7. Error and Response Semantics

Current functional response behavior:
- 200: successful read operations, including not-found-as-null for single lookup.
- 201: successful create and successful update.
- 404: missing mandatory field in controller-level checks (title for create, id for update).
- 500: unsupported author query and other unhandled runtime failures.

Business interpretation:
- HTTP status usage is technical-current, not fully REST-conventional.
- Some validation/business failures surface as 404 or 500 instead of 400/422.

## 8. Data Persistence Rules

Persistence store:
- MongoDB database: bookstore.
- Collection: books.

Category data source in runtime:
- Static in application code, not read from categories collection.

Business impact:
- Changing categories in Mongo categories collection does not change API behavior.
- Category policy must be changed in application code deployment.

## 9. Non-Functional Constraints with Business Impact

- Service endpoint base URI is fixed to port 8080 and /api path.
- Mongo connection URI is hardcoded to mongodb://mongodb:27017.
- No authentication/authorization in current implementation.
- No soft delete/hard delete process.

Business impact:
- Environment assumptions must match deployment topology.
- All API consumers currently have full read/write capability.

## 10. Business Rules Traceability to Delivered Behavior

Behavior source files:
- src/main/java/com/bookstore/controller/BookController.java
- src/main/java/com/bookstore/service/BookService.java
- src/main/java/com/bookstore/model/Category.java
- src/main/java/com/bookstore/model/Book.java
- src/main/java/com/bookstore/controller/CreateBookDTO.java
- src/main/java/com/bookstore/controller/UpdateBookDTO.java
- documentation/openapi.yaml

Validation evidence:
- src/test/java/com/bookstore/controller/BookControllerTest.java validates create happy path only.

## 11. Backlog Candidates (Business-Driven Improvements)

Recommended product backlog items from current rule set:
- Add robust input validation (required fields, non-blank title, valid category).
- Return business-appropriate error codes/messages for invalid input.
- Implement author filter for single-book query.
- Fix id lookup equality logic for deterministic retrieval.
- Align read-not-found behavior to explicit status (for example 404).
- Add update support for bibliographic metadata when business needs it.
- Define reactivation policy and inactiveDate retention rule.
- Introduce role-based access policy for write operations.
- Expand automated tests for list/filter/get/update/error scenarios.
