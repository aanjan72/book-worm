# ICA Agent test-generation brief

Use this prompt in ICA Agent with the test scenario or API test-case generator. Attach `docs/api/05-API-DESIGN.md`, `docs/requirements/01-FUNCTIONAL-REQUIREMENTS.md`, and the relevant controller, DTO and service source. Treat ICA output as a draft to review; do not paste unreviewed generated tests into the project.

## Prompt

You are generating reviewable tests for the Book Worm IBM Applied AI Specialist capstone. Generate test cases for the attached Spring Boot REST API and React customer flows. PostgreSQL is the persistence target; Flyway owns the schema. Payment is simulated and must never contact a real payment provider.

Return a table with: test ID, requirement or endpoint, preconditions/fixtures, request or user action, expected HTTP/UI result, expected database change, and whether it is unit, integration, API, or UI coverage. Include positive, validation, authorization, boundary and failure cases. Avoid asserting implementation details that are not externally observable.

Cover these journeys:

1. Register, log in, receive a JWT, access `/users/me`; protected resources reject missing or invalid tokens.
2. Browse categories and books, search/filter/paginate, open detail, view reviews and related books.
3. Add/update/remove cart items, enforce available format and stock, apply/remove valid and invalid coupons, and calculate subtotal, tax, discount and total.
4. Save/select an address, place an order, create a payment using each supported simulated method, show confirmation and retain an order history.
5. Cancel an eligible order inside 48 hours; reject cancellation after the time limit or after shipment.
6. Track shipment events, submit a review once per user/book, recalculate average rating, and return recommendations.
7. Check ownership boundaries: one customer cannot read or mutate another customer's cart, address, wishlist, order, payment or shipment.

For each scenario, flag missing API support or ambiguous requirements instead of inventing behavior. Use JUnit 5, Mockito and AssertJ for unit tests, Spring Boot/Testcontainers for PostgreSQL integration tests, and React Testing Library for UI tests where appropriate. Return a separate list of highest-risk gaps and a proposed execution order. Do not claim tests passed; only describe expected assertions.

## Review and execution notes

- Compare generated cases to the actual OpenAPI response schemas and service rules.
- Check cleanup/isolation, unique test data, time handling around the 48-hour boundary, and security ownership checks.
- Add tests only after review, then run them against the configured test environment and save the actual result with the PR.
- Attach the reviewed ICA output or a brief test-generation record to the capstone evidence.
