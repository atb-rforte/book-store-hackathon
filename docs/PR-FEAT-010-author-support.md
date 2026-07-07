# Pull Request: FEAT-010 Author Support

## Branch
feat-010-author-support

## Goal
Implement FEAT-010 by introducing Author as a first-class entity and linking Books to Authors, while preserving existing Book API behavior.

## Proposed Changes
- Add new Author domain model with lifecycle fields: id, name, birthDate, nationality, email, active, createdAt, updatedAt.
- Add Author management API endpoints:
  - `GET /api/authors` (optional `activeOnly=true|false` filter)
  - `GET /api/authors/{id}`
  - `POST /api/authors`
  - `DELETE /api/authors/{id}` (soft-delete)
- Add `AuthorService` with MongoDB persistence for create, list, get, and soft-delete operations.
- Extend Book model and create payload with `authorId` to represent one-to-many relationship (one author to many books).
- Implement author-based Book query support:
  - `GET /api/books?authorId=...`
  - `GET /api/books/single?author=...`
- Keep backward compatibility with legacy `author` string field while introducing `authorId`.
- Register Author controller in application bootstrap.
- Update `documentation/openapi.yaml` to include Author endpoints and Book `authorId` support.
- Expand tests for new and updated behavior across controller, service, model, and DTO layers.

## Why This Change
- Removes author data duplication risk by introducing dedicated author records.
- Enables operational management of authors independently from books.
- Supports richer author metadata and filtering use cases required by FEAT-010.

## Validation
- `mvn test`
- `mvn verify` (includes JaCoCo coverage check with minimum 70% line coverage)

## Risks and Mitigations
- Risk: Existing clients only using `author` string.
  - Mitigation: Keep `author` field and behavior; add `authorId` as additive capability.
- Risk: Soft-deleted authors still referenced by books.
  - Mitigation: Soft-delete only changes author active state; no destructive change in books.

## Out of Scope
- Enforcing referential integrity between books and authors at database level.
- Migration script to backfill existing books with `authorId`.
