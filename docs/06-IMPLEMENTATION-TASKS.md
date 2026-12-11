# Implementation Task Plan

> This is the original phase plan, not a current completion report. The repository already contains implementation files for all eight phases, but source presence does not establish that a phase gate passed. Use [`submission/CAPSTONE-READINESS.md`](submission/CAPSTONE-READINESS.md) for the current evidence-based status and remaining owner actions.

## Overview

Delivery is structured into 8 phases, each with a gate review before the next begins. Each phase produces working, tested, deployable code.

---

## Phase 0 — Project Setup
**Goal:** Repository, tooling, and project scaffolding are in place and build passes.  
**Gate:** `mvn clean install` and `npm install` both succeed. README explains how to run locally.

| ID | Task | Effort |
|----|------|--------|
| P0-1 | Initialize Git repository, create .gitignore, README.md | S |
| P0-2 | Create Spring Boot 3 project via Spring Initializr (Java 21, Maven) | S |
| P0-3 | Add all backend dependencies to pom.xml (Spring Web, Security, Data JPA, Flyway, OpenAPI, MapStruct, Lombok, Testcontainers, JWT) | S |
| P0-4 | Configure application.properties for PostgreSQL, Flyway, server port, logging | S |
| P0-5 | Create Docker Compose with postgres:16 service | S |
| P0-6 | Scaffold React app with Vite, install Tailwind CSS, React Router v6, Axios | S |
| P0-7 | Create frontend .env.example with API base URL | S |
| P0-8 | Write project README with setup and run instructions | S |
| P0-9 | Create .github/workflows stub for CI pipeline | S |

**Deliverables:**
- `backend/pom.xml` with all dependencies
- `backend/src/main/resources/application.properties`
- `docker-compose.yml`
- `frontend/package.json` with all dependencies
- `README.md`

---

## Phase 1 — Database Schema
**Goal:** PostgreSQL schema is fully created and seeded via Flyway migrations.  
**Gate:** `mvn flyway:migrate` succeeds; all tables and seed data present in DB; schema verified with psql.

| ID | Task | Effort |
|----|------|--------|
| P1-1 | Write V1__initial_schema.sql (all tables, PKs, FKs, indexes) | M |
| P1-2 | Write V2__seed_categories.sql (20 categories) | S |
| P1-3 | Write V3__seed_authors.sql (10 authors) | S |
| P1-4 | Write V4__seed_publishers.sql (5 publishers) | S |
| P1-5 | Write V5__seed_books.sql (30 books with formats, author/category links) | M |
| P1-6 | Write V6__seed_coupons.sql (3 test coupons) | S |
| P1-7 | Write V7__seed_admin_user.sql (admin account with hashed password) | S |
| P1-8 | Verify schema integrity with queries | S |

**Deliverables:**
- `backend/src/main/resources/db/migration/V1__initial_schema.sql`
- `backend/src/main/resources/db/migration/V2-V7_*.sql`

---

## Phase 2 — Security & User Management
**Goal:** Registration, login, JWT auth, and RBAC are working. All protected endpoints reject unauthenticated requests.  
**Gate:** Auth integration tests pass. Login returns valid JWT. Endpoints return 401/403 without token.

| ID | Task | Effort |
|----|------|--------|
| P2-1 | Create BaseEntity.java with audit fields | S |
| P2-2 | Create User, Address JPA entities | S |
| P2-3 | Create UserRepository, AddressRepository | S |
| P2-4 | Create RegisterRequest, LoginRequest, LoginResponse DTOs with validation | S |
| P2-5 | Create UserMapper (MapStruct) | S |
| P2-6 | Implement AuthService (register, login, password hashing with BCrypt) | M |
| P2-7 | Implement UserService (profile, address CRUD) | M |
| P2-8 | Implement JwtProvider (generate, validate, extract claims) | S |
| P2-9 | Implement JwtAuthFilter | S |
| P2-10 | Implement CustomUserDetailsService | S |
| P2-11 | Configure SecurityConfig (RBAC, CSRF, CORS, endpoint rules) | M |
| P2-12 | Create AuthController (/auth/register, /auth/login) | S |
| P2-13 | Create UserController (/users/me, /users/me/addresses) | S |
| P2-14 | Create GlobalExceptionHandler (ValidationException, auth errors) | S |
| P2-15 | Write unit tests: AuthService, JwtProvider | M |
| P2-16 | Write integration tests: register, login, protected endpoint access | M |

**Deliverables:**
- Full security module in `backend/src/main/java/com/bookworm/security/`
- Full user module
- 80%+ test coverage for auth

---

## Phase 3 — Catalog
**Goal:** Books, categories, authors, publishers are browsable and searchable via API.  
**Gate:** GET /books returns paginated results; GET /books/{id} returns full details; search filters work; all catalog tests pass.

| ID | Task | Effort |
|----|------|--------|
| P3-1 | Create Book, BookFormat, Author, Publisher, Category JPA entities with relationships | M |
| P3-2 | Create repositories for all catalog entities (with Specifications for filtering) | M |
| P3-3 | Create request/response DTOs: BookCardResponse, BookDetailResponse, AuthorResponse, etc. | M |
| P3-4 | Create MapStruct mappers for catalog entities | S |
| P3-5 | Implement BookService (list with filter+paginate, getById, bestsellers, new releases, related) | L |
| P3-6 | Implement CategoryService | S |
| P3-7 | Implement AuthorService | S |
| P3-8 | Implement PublisherService | S |
| P3-9 | Implement SearchService (full-text search using PostgreSQL tsvector) | M |
| P3-10 | Create BookController, CategoryController, AuthorController, PublisherController, SearchController | M |
| P3-11 | Write unit tests for all catalog services | M |
| P3-12 | Write integration tests for catalog endpoints | M |

**Deliverables:**
- Full catalog module
- Pagination and filtering working
- Search working via /search endpoint

---

## Phase 4 — Shopping (Cart & Wishlist)
**Goal:** Cart and wishlist operations work for both guests and authenticated users.  
**Gate:** Add/update/remove cart items; apply/remove coupon; cart totals calculated correctly; wishlist CRUD works.

| ID | Task | Effort |
|----|------|--------|
| P4-1 | Create Cart, CartItem, Wishlist, WishlistItem JPA entities | S |
| P4-2 | Create Cart and Wishlist repositories | S |
| P4-3 | Create Coupon entity, repository | S |
| P4-4 | Create cart/wishlist DTOs | S |
| P4-5 | Implement CartService (create/get cart for user/session, add/update/remove item, apply coupon, calculate totals) | L |
| P4-6 | Implement CouponService (validate code, apply discount, check rules) | M |
| P4-7 | Implement WishlistService | M |
| P4-8 | Create CartController, WishlistController, CouponController | M |
| P4-9 | Write unit tests for CartService and CouponService | M |
| P4-10 | Write integration tests for cart and wishlist endpoints | M |

**Deliverables:**
- Shopping module complete
- Guest cart via session header
- Coupon validation and discount

---

## Phase 5 — Orders & Payments
**Goal:** Complete checkout flow — place order from cart, pay, receive confirmation. Cancel within 48 hours.  
**Gate:** End-to-end flow: add to cart → place order → pay → see order confirmation → cancel → order cancelled.

| ID | Task | Effort |
|----|------|--------|
| P5-1 | Create Order, OrderItem, OrderAddress JPA entities | M |
| P5-2 | Create Payment JPA entity | S |
| P5-3 | Create order and payment repositories | S |
| P5-4 | Create order and payment DTOs | M |
| P5-5 | Implement OrderService (placeOrder: snapshot items, calculate total, create order; getOrder; listOrders; cancelOrder with 48h rule) | L |
| P5-6 | Implement PaymentService (initiate, simulate success/failure, link to order) | M |
| P5-7 | Create OrderController, PaymentController | M |
| P5-8 | Implement order state machine (PLACED → PROCESSING → SHIPPED → DELIVERED; cancel constraints) | M |
| P5-9 | Trigger simulated shipment creation on order placed | S |
| P5-10 | Write unit tests for OrderService (place, cancel, state transitions) | M |
| P5-11 | Write integration tests for order flow | M |

**Deliverables:**
- Orders module complete
- Payments module (simulated)
- Order state machine enforced

---

## Phase 6 — Shipping, Reviews & Recommendations
**Goal:** Shipment tracking, reviews, and recommendations are functional.  
**Gate:** Shipment tracking events returned; review submitted and appears on book; recommendations returned for user.

| ID | Task | Effort |
|----|------|--------|
| P6-1 | Create Shipment, ShipmentEvent JPA entities | S |
| P6-2 | Implement ShipmentService (create on order placed, simulate status progression) | M |
| P6-3 | Create ShipmentController | S |
| P6-4 | Create Review JPA entity and repository | S |
| P6-5 | Implement ReviewService (submit, list, recalculate book rating) | M |
| P6-6 | Create ReviewController | S |
| P6-7 | Implement RecommendationService (rule-based: order history → same categories, popular books for new users) | M |
| P6-8 | Create RecommendationController | S |
| P6-9 | Write tests for Review and Recommendation services | M |

**Deliverables:**
- Shipping module with tracking
- Reviews with rating recalculation
- Recommendations

---

## Phase 7 — React Frontend
**Goal:** All IBM customer journey screens are functional and connected to the backend API.  
**Gate:** All pages render, navigate correctly, and complete actions successfully against running backend.

| ID | Task | Effort |
|----|------|--------|
| P7-1 | Configure Vite proxy, Axios client with JWT interceptor, auth context | M |
| P7-2 | Build Login and Register pages (FR-1.1, FR-1.2, FR-1.3) | M |
| P7-3 | Build Navbar with category nav, search bar, cart icon, user menu | M |
| P7-4 | Build Home page (Recommended, Bestsellers, New Launches sections with BookCards) | M |
| P7-5 | Build BookCard component (cover, title, author, format, price, delivery date) | S |
| P7-6 | Build Catalog page with category sidebar, filters, sort, pagination | L |
| P7-7 | Build BookDetail page (full info, About Writer, Reviews section, Related Reads, Add to Cart/Wishlist) | L |
| P7-8 | Build Cart page (items, quantity controls, cart summary, recommendations) | M |
| P7-9 | Build Checkout page (address selection/entry, order summary) | M |
| P7-10 | Build Payment page (method selection, card form, Pay Now) | M |
| P7-11 | Build Order Confirmation page (success, order details, Continue Shopping) | S |
| P7-12 | Build Order History page (list of orders with Buy Again) | M |
| P7-13 | Build Order Detail page (full detail, shipment tracking, cancel button) | M |
| P7-14 | Build Wishlist page | S |
| P7-15 | Implement ProtectedRoute for authenticated pages | S |
| P7-16 | Responsive design pass: mobile and tablet breakpoints | M |
| P7-17 | Loading states, error messages, empty states for all pages | M |
| P7-18 | Frontend component tests (React Testing Library) | M |

**Deliverables:**
- All 12 screens from wireframes implemented
- All IBM customer journey steps coverable end-to-end
- Responsive design

---

## Phase 8 — Containerization, CI/CD & Finalization
**Goal:** Application runs in Docker Compose; CI pipeline defined; production-readiness review documented.  
**Gate:** `docker-compose up` starts the full stack; CI pipeline runs tests; README is complete.

| ID | Task | Effort |
|----|------|--------|
| P8-1 | Write Dockerfile for backend (multi-stage, Java 21) | S |
| P8-2 | Write Dockerfile for frontend (multi-stage, Nginx) | S |
| P8-3 | Complete docker-compose.yml (postgres, backend, frontend, health checks) | M |
| P8-4 | Write GitHub Actions CI workflow (build, test, Dockerize) | M |
| P8-5 | (Optional) Write AWS CloudFormation templates for App Runner + RDS + ECR | L |
| P8-6 | (Optional) Set up AWS deployment | L |
| P8-7 | Write OpenAPI spec (openapi.yaml) from annotations | M |
| P8-8 | Verify ≥80% test coverage and generate report | M |
| P8-9 | Write production readiness review document | M |
| P8-10 | Update README with full setup, run, test, and deployment instructions | M |
| P8-11 | Final end-to-end test of all IBM customer journeys | M |

---

## Effort Key

| Symbol | Range |
|--------|-------|
| S (Small) | < 1 hour |
| M (Medium) | 1-3 hours |
| L (Large) | 3-6 hours |

---

## Phase Gate Checklist

Before starting each phase, the previous phase gate must pass:

### Phase 0 Gate ✓
- [ ] Backend compiles with `mvn clean install`
- [ ] Frontend installs with `npm install`
- [ ] Docker Compose starts PostgreSQL

### Phase 1 Gate
- [ ] All Flyway migrations apply cleanly
- [ ] All expected tables exist
- [ ] Seed data is present and queryable

### Phase 2 Gate
- [ ] POST /auth/register creates user
- [ ] POST /auth/login returns JWT
- [ ] Protected endpoints return 401 without token
- [ ] Protected endpoints return 403 for wrong role
- [ ] Auth service unit tests pass

### Phase 3 Gate
- [ ] GET /books returns paginated book list
- [ ] GET /books?category= filters correctly
- [ ] GET /books/{id} returns full book details
- [ ] GET /search?q= returns relevant results
- [ ] Catalog tests pass

### Phase 4 Gate
- [ ] POST /cart/items adds item, returns updated cart
- [ ] PUT /cart/items/{id} updates quantity
- [ ] DELETE /cart/items/{id} removes item
- [ ] POST /cart/coupon applies valid coupon
- [ ] Cart totals (subtotal, tax, discount, total) are correct
- [ ] Wishlist CRUD works

### Phase 5 Gate
- [ ] POST /orders creates order from cart
- [ ] Order items have price snapshots
- [ ] POST /payments initiates simulated payment
- [ ] Payment success updates order status
- [ ] GET /orders lists user orders
- [ ] POST /orders/{id}/cancel cancels within 48h
- [ ] Cannot cancel after 48h (returns 422)
- [ ] Cannot cancel SHIPPED orders (returns 422)

### Phase 6 Gate
- [ ] GET /shipments/order/{orderId} returns shipment info
- [ ] GET /shipments/{id}/tracking returns events
- [ ] POST /books/{id}/reviews submits review
- [ ] Book average_rating updated after review
- [ ] GET /recommendations returns relevant books

### Phase 7 Gate
- [ ] All 12 pages render without errors
- [ ] Login and registration flow works
- [ ] Add to cart and checkout flow works end-to-end
- [ ] Payment and order confirmation display correctly
- [ ] Order history and cancel flow works
- [ ] Responsive on mobile viewport

### Phase 8 Gate
- [ ] `docker-compose up` starts all services
- [ ] API accessible at http://localhost:8080
- [ ] Frontend accessible at http://localhost:3000
- [ ] CI pipeline runs and passes
- [ ] Test coverage ≥ 80%
- [ ] OpenAPI spec generated and accurate
- [ ] README complete

---

## Dependency Map

```
Phase 0 (Setup)
    ↓
Phase 1 (Database)
    ↓
Phase 2 (Auth) ──── can proceed in parallel with Phase 1 completion
    ↓
Phase 3 (Catalog)
    ↓
Phase 4 (Shopping) ──── depends on Catalog
    ↓
Phase 5 (Orders)   ──── depends on Shopping
    ↓
Phase 6 (Shipping/Reviews) ─── depends on Orders (Shipping), Catalog (Reviews)
    ↓
Phase 7 (Frontend) ──── depends on all backend phases
    ↓
Phase 8 (Deploy/Finalize)
```

---

**Version:** 1.0  
**Status:** Awaiting Phase 0 approval to begin
