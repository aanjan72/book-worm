# Test Strategy

## Overview

The testing strategy targets ≥80% code coverage on the backend and validates all IBM customer journeys end-to-end.

---

## Test Pyramid

```
        ┌────────────┐
        │  E2E Tests │  (manual + Playwright, optional)
        │    (few)   │
        ├────────────┤
        │Integration │  (Testcontainers + PostgreSQL)
        │  Tests     │  full API flows
        ├────────────┤
        │  Unit      │  services, mappers, validators
        │  Tests     │  Mockito, JUnit 5, AssertJ
        └────────────┘
```

---

## Backend Test Plan

### Unit Tests (Service Layer)

Each service gets its own test class using Mockito for dependencies.

| Service | Tests |
|---------|-------|
| AuthService | register success, register duplicate email, register duplicate phone, login success, login wrong password, login inactive user |
| JwtProvider | generate token, validate token, extract user ID, expired token |
| BookService | list books (paginated), filter by category, filter by format, filter by price range, get by ID (found), get by ID (not found), get bestsellers, get new releases, get related |
| SearchService | search by keyword (title match), search by keyword (author match), empty query, no results |
| CartService | create cart, add item, add item (already in cart increases qty), update quantity, remove item, apply valid coupon, apply expired coupon, apply coupon minimum not met, remove coupon, calculate totals |
| CouponService | validate active coupon, validate expired coupon, validate exhausted coupon, validate minimum not met |
| OrderService | place order (success), place order (empty cart), place order (item unavailable), cancel within 48h, cancel after 48h (throws), cancel shipped order (throws), list orders, get order |
| PaymentService | simulate success, simulate failure |
| ReviewService | submit review, submit duplicate review (throws or updates), recalculate rating |
| ShipmentService | create shipment, get tracking, simulate status update |
| RecommendationService | recommendations for user with history, recommendations for new user (fallback to popular) |

### Integration Tests (Controller / Repository Layer)

Using Testcontainers with real PostgreSQL container.

| Test Class | Scenarios |
|------------|-----------|
| AuthControllerIT | POST /auth/register, POST /auth/login, duplicate registration 409, bad credentials 401 |
| BookControllerIT | GET /books (paginated), GET /books?category, GET /books/{id}, GET /books/bestsellers |
| SearchControllerIT | GET /search?q=dune |
| CartControllerIT | Full cart lifecycle (add, update, remove, coupon) |
| OrderControllerIT | Full order flow: cart → place order → verify order created |
| PaymentControllerIT | POST /payments → SUCCESS, link to order |
| CancelOrderIT | Cancel within 48h → 200, cancel after 48h → 422, cancel shipped → 422 |
| ReviewControllerIT | POST review → 201, GET reviews for book, duplicate → 409 |
| SecurityIT | Unauthenticated access → 401, wrong role → 403 |

### Repository Tests

Using `@DataJpaTest` with H2 (or Testcontainers for PostgreSQL-specific features).

| Repository | Tests |
|------------|-------|
| UserRepository | findByEmail, existsByEmail, findActiveById |
| BookRepository | findWithFilters (Specification), findBestsellers, findNewReleases |
| CartRepository | findActiveCartByUser, findActiveCartBySession |
| OrderRepository | findByUserId (paginated), findByIdAndUserId |
| ReviewRepository | findByBookId (paginated), existsByBookIdAndUserId |

---

## Frontend Test Plan

Using React Testing Library + Vitest.

| Component/Page | Tests |
|----------------|-------|
| LoginPage | renders form, submits valid credentials, shows error on failure |
| BookCard | renders cover, title, price, delivery date |
| BookFilters | applies category filter, clears filters |
| CartItem | renders item, decrease/increase quantity, remove |
| CartSummary | shows subtotal, tax, total; shows coupon discount |
| OrderConfirmation | shows success message and order details |
| ProtectedRoute | redirects guest to login |
| AuthContext | provides user, updates on login/logout |

---

## Coverage Targets

| Layer | Target |
|-------|--------|
| Services (backend) | ≥80% line coverage |
| Controllers (backend) | ≥80% via integration tests |
| Repositories (backend) | Key query methods tested |
| Frontend components | Key user interactions tested |

Coverage report generated with JaCoCo on backend (`mvn test jacoco:report`).

---

## Test Data Strategy

- Flyway seed migrations provide baseline catalog data
- Integration tests use `@Transactional` and roll back after each test, or use test-specific fixtures
- Testcontainers spins up a fresh PostgreSQL instance per test suite run
- No production data ever used in tests

---

## IBM ICA Agent Test Generation (Capstone Reference)

The IBM capstone materials mention the ICA Agent for:
- Test Scenario Generator
- API Testcase Generator
- React test case generator

Where ICA Agent tooling is available, use it to augment the hand-written tests above. The test classes listed here serve as the baseline; ICA Agent output supplements them.

---

**Version:** 1.0  
**Status:** Draft - Pending Review
