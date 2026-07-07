# Pull Request: refactor

## Goal
Raise code quality, make book operations unit-testable, and enforce a minimum 70% line coverage gate.

## Proposed Changes
- Refactor `BookService` to separate MongoDB wiring from selection and mapping logic.
- Fix the book lookup bug that compared IDs with `==` instead of value equality.
- Simplify controller branching and make required-request checks explicit.
- Add focused JUnit tests for service, controller, models, and DTOs.
- Add a JaCoCo verification rule that fails the build if line coverage drops below 70%.

## Validation
- `mvn test`
- `mvn verify`

## Notes
- Existing API behavior stays the same for missing title or missing ID requests.
- Author filtering still returns a 500-style failure because that endpoint is not implemented yet.