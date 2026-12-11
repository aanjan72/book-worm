# Architecture Design

## System Architecture Overview

Book Worm is a full-stack monolithic application with a clean layered backend and a React single-page frontend. The architecture is designed for local development and optional AWS deployment.

```
┌──────────────────────────────────────────────────────────────────────┐
│                        BOOK WORM SYSTEM                              │
│                                                                      │
│  ┌────────────────────────────────────────────────────────────────┐  │
│  │                    React Frontend (SPA)                        │  │
│  │  Pages: Home │ Catalog │ BookDetail │ Cart │ Checkout │ Orders │  │
│  │  State: React Context / TanStack Query                         │  │
│  │  Routing: React Router v6                                      │  │
│  │  Styling: Tailwind CSS                                         │  │
│  └───────────────────────────┬────────────────────────────────────┘  │
│                              │  HTTP/REST (JSON)                     │
│                              │  Authorization: Bearer <JWT>          │
│  ┌───────────────────────────▼────────────────────────────────────┐  │
│  │                Spring Boot Backend (REST API)                  │  │
│  │                                                                │  │
│  │  ┌──────────┐  ┌──────────┐  ┌────────────┐  ┌────────────┐  │  │
│  │  │  Auth &  │  │ Catalog  │  │  Shopping  │  │  Orders &  │  │  │
│  │  │  Users   │  │ Module   │  │  Module    │  │  Payments  │  │  │
│  │  └──────────┘  └──────────┘  └────────────┘  └────────────┘  │  │
│  │                                                                │  │
│  │  ┌──────────┐  ┌──────────┐  ┌────────────────────────────┐  │  │
│  │  │ Reviews  │  │ Shipping │  │  Recommendations           │  │  │
│  │  │ Module   │  │ Module   │  │  Module                    │  │  │
│  │  └──────────┘  └──────────┘  └────────────────────────────┘  │  │
│  │                                                                │  │
│  │  Cross-cutting: Security │ Exception Handling │ Logging       │  │
│  └───────────────────────────┬────────────────────────────────────┘  │
│                              │  JDBC / Spring Data JPA               │
│  ┌───────────────────────────▼────────────────────────────────────┐  │
│  │                      PostgreSQL Database                       │  │
│  │  Schemas: users, catalog, shopping, orders, payments, reviews  │  │
│  │  Migrations: Flyway                                            │  │
│  └────────────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────┘
```

---

## Backend Layered Architecture

```
┌─────────────────────────────────────────────────────┐
│                   Controller Layer                   │
│  REST endpoints, request validation, auth guards     │
│  DTOs in, DTOs out                                   │
├─────────────────────────────────────────────────────┤
│                   Service Layer                      │
│  Business logic, transactions, domain rules          │
│  Calls repositories, publishes events                │
├─────────────────────────────────────────────────────┤
│                  Repository Layer                    │
│  Spring Data JPA, custom queries, specifications     │
│  Data access only                                    │
├─────────────────────────────────────────────────────┤
│                   Entity / Model Layer               │
│  JPA entities, domain objects                        │
│  Hibernate mappings, relationships                   │
├─────────────────────────────────────────────────────┤
│                   Database Layer                     │
│  PostgreSQL, Flyway migrations, indexes              │
└─────────────────────────────────────────────────────┘
```

---

## Backend Package Structure

```
com.bookworm
├── BookWormApplication.java                 # Main class
│
├── config/                                  # Configuration
│   ├── SecurityConfig.java
│   ├── JwtConfig.java
│   ├── OpenApiConfig.java
│   ├── CorsConfig.java
│   └── FlywayConfig.java
│
├── security/                                # Auth & security
│   ├── JwtProvider.java
│   ├── JwtAuthFilter.java
│   ├── UserPrincipal.java
│   └── CustomUserDetailsService.java
│
├── exception/                               # Error handling
│   ├── GlobalExceptionHandler.java
│   ├── BookNotFoundException.java
│   ├── UserNotFoundException.java
│   ├── InsufficientStockException.java
│   ├── OrderCancellationException.java
│   ├── PaymentException.java
│   └── ValidationException.java
│
├── common/                                  # Shared utilities
│   ├── dto/
│   │   ├── PageableResponse.java
│   │   ├── ErrorResponse.java
│   │   └── SuccessResponse.java
│   ├── entity/
│   │   └── BaseEntity.java                  # Audit fields
│   └── validator/
│
├── user/                                    # Identity context
│   ├── controller/
│   │   ├── AuthController.java
│   │   └── UserController.java
│   ├── service/
│   │   ├── AuthService.java
│   │   └── UserService.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   └── AddressRepository.java
│   ├── entity/
│   │   ├── User.java
│   │   └── Address.java
│   ├── dto/
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   ├── UserResponse.java
│   │   └── AddressRequest.java
│   └── mapper/
│       └── UserMapper.java
│
├── catalog/                                 # Catalog context
│   ├── controller/
│   │   ├── BookController.java
│   │   ├── AuthorController.java
│   │   ├── PublisherController.java
│   │   ├── CategoryController.java
│   │   └── SearchController.java
│   ├── service/
│   │   ├── BookService.java
│   │   ├── AuthorService.java
│   │   ├── PublisherService.java
│   │   ├── CategoryService.java
│   │   └── SearchService.java
│   ├── repository/
│   │   ├── BookRepository.java
│   │   ├── AuthorRepository.java
│   │   ├── PublisherRepository.java
│   │   └── CategoryRepository.java
│   ├── entity/
│   │   ├── Book.java
│   │   ├── BookFormat.java
│   │   ├── Author.java
│   │   ├── Publisher.java
│   │   └── Category.java
│   ├── dto/
│   │   ├── BookCardResponse.java
│   │   ├── BookDetailResponse.java
│   │   ├── AuthorResponse.java
│   │   ├── PublisherResponse.java
│   │   ├── CategoryResponse.java
│   │   └── SearchRequest.java
│   └── mapper/
│       ├── BookMapper.java
│       ├── AuthorMapper.java
│       └── CategoryMapper.java
│
├── shopping/                                # Shopping context
│   ├── controller/
│   │   ├── CartController.java
│   │   └── WishlistController.java
│   ├── service/
│   │   ├── CartService.java
│   │   └── WishlistService.java
│   ├── repository/
│   │   ├── CartRepository.java
│   │   ├── CartItemRepository.java
│   │   └── WishlistRepository.java
│   ├── entity/
│   │   ├── Cart.java
│   │   ├── CartItem.java
│   │   ├── Wishlist.java
│   │   └── WishlistItem.java
│   ├── dto/
│   │   ├── CartResponse.java
│   │   ├── CartItemRequest.java
│   │   └── WishlistResponse.java
│   └── mapper/
│       └── CartMapper.java
│
├── order/                                   # Order context
│   ├── controller/
│   │   └── OrderController.java
│   ├── service/
│   │   └── OrderService.java
│   ├── repository/
│   │   └── OrderRepository.java
│   ├── entity/
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── OrderAddress.java
│   ├── dto/
│   │   ├── PlaceOrderRequest.java
│   │   ├── OrderSummaryResponse.java
│   │   └── OrderDetailResponse.java
│   └── mapper/
│       └── OrderMapper.java
│
├── payment/                                 # Payment context
│   ├── controller/
│   │   └── PaymentController.java
│   ├── service/
│   │   └── PaymentService.java
│   ├── repository/
│   │   └── PaymentRepository.java
│   ├── entity/
│   │   └── Payment.java
│   ├── dto/
│   │   ├── PaymentRequest.java
│   │   └── PaymentResponse.java
│   └── mapper/
│       └── PaymentMapper.java
│
├── shipping/                                # Shipping context
│   ├── controller/
│   │   └── ShipmentController.java
│   ├── service/
│   │   └── ShipmentService.java
│   ├── repository/
│   │   ├── ShipmentRepository.java
│   │   └── ShipmentEventRepository.java
│   ├── entity/
│   │   ├── Shipment.java
│   │   └── ShipmentEvent.java
│   ├── dto/
│   │   └── ShipmentResponse.java
│   └── mapper/
│       └── ShipmentMapper.java
│
├── review/                                  # Review context
│   ├── controller/
│   │   └── ReviewController.java
│   ├── service/
│   │   └── ReviewService.java
│   ├── repository/
│   │   └── ReviewRepository.java
│   ├── entity/
│   │   └── Review.java
│   ├── dto/
│   │   ├── ReviewRequest.java
│   │   └── ReviewResponse.java
│   └── mapper/
│       └── ReviewMapper.java
│
├── coupon/                                  # Coupon context
│   ├── controller/
│   │   └── CouponController.java
│   ├── service/
│   │   └── CouponService.java
│   ├── repository/
│   │   └── CouponRepository.java
│   ├── entity/
│   │   └── Coupon.java
│   ├── dto/
│   │   ├── CouponValidateRequest.java
│   │   └── CouponResponse.java
│   └── mapper/
│       └── CouponMapper.java
│
└── recommendation/                          # Recommendation context
    ├── controller/
    │   └── RecommendationController.java
    ├── service/
    │   └── RecommendationService.java
    └── dto/
        └── RecommendationResponse.java
```

---

## Frontend Structure

```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── main.jsx                             # Entry point
│   ├── App.jsx                              # Router and layout
│   │
│   ├── components/                          # Reusable components
│   │   ├── common/
│   │   │   ├── Navbar.jsx
│   │   │   ├── Footer.jsx
│   │   │   ├── Loading.jsx
│   │   │   ├── ErrorMessage.jsx
│   │   │   ├── Pagination.jsx
│   │   │   └── StarRating.jsx
│   │   ├── book/
│   │   │   ├── BookCard.jsx
│   │   │   ├── BookGrid.jsx
│   │   │   ├── BookFilters.jsx
│   │   │   └── BookSection.jsx
│   │   ├── cart/
│   │   │   ├── CartItem.jsx
│   │   │   └── CartSummary.jsx
│   │   └── auth/
│   │       └── ProtectedRoute.jsx
│   │
│   ├── pages/                               # Page components
│   │   ├── Home.jsx
│   │   ├── Login.jsx
│   │   ├── Register.jsx
│   │   ├── Catalog.jsx
│   │   ├── BookDetail.jsx
│   │   ├── Cart.jsx
│   │   ├── Checkout.jsx
│   │   ├── Payment.jsx
│   │   ├── OrderConfirmation.jsx
│   │   ├── OrderHistory.jsx
│   │   ├── OrderDetail.jsx
│   │   ├── Wishlist.jsx
│   │   └── NotFound.jsx
│   │
│   ├── api/                                 # API layer
│   │   ├── client.js                        # Axios instance
│   │   ├── auth.js
│   │   ├── books.js
│   │   ├── cart.js
│   │   ├── orders.js
│   │   ├── payment.js
│   │   └── user.js
│   │
│   ├── context/                             # State management
│   │   ├── AuthContext.jsx
│   │   └── CartContext.jsx
│   │
│   ├── hooks/                               # Custom hooks
│   │   ├── useAuth.js
│   │   ├── useCart.js
│   │   └── usePagination.js
│   │
│   └── utils/
│       ├── formatters.js
│       └── validators.js
│
├── package.json
├── vite.config.js
├── tailwind.config.js
└── .env.example
```

---

## Security Architecture

### Authentication Flow

```
Client                    API                    DB
  │                        │                      │
  │── POST /auth/login ──→ │                      │
  │                        │── SELECT user ──→    │
  │                        │←── user record ───   │
  │                        │  validate password   │
  │←── JWT token ─────── │                      │
  │                        │                      │
  │── GET /api/... ───── │                      │
  │   Bearer <token>       │                      │
  │                        │  validate JWT        │
  │                        │  extract role        │
  │←── protected data ── │                      │
```

### RBAC Matrix

| Resource | GUEST | CUSTOMER | ADMIN |
|----------|-------|----------|-------|
| Browse catalog | ✓ | ✓ | ✓ |
| Search books | ✓ | ✓ | ✓ |
| View book details | ✓ | ✓ | ✓ |
| Manage cart | ✓ (session) | ✓ (persisted) | ✓ |
| Manage wishlist | ✗ | ✓ | ✓ |
| Place order | ✗ | ✓ | ✓ |
| View own orders | ✗ | ✓ | ✓ |
| Cancel own order | ✗ | ✓ | ✓ |
| Submit review | ✗ | ✓ | ✓ |
| View recommendations | ✗ | ✓ | ✓ |
| Manage catalog | ✗ | ✗ | ✓ |
| Manage all orders | ✗ | ✗ | ✓ |
| Manage coupons | ✗ | ✗ | ✓ |

### JWT Token Structure

```json
{
  "sub": "user-uuid",
  "email": "user@email.com",
  "roles": ["ROLE_CUSTOMER"],
  "iat": 1700000000,
  "exp": 1700086400
}
```

Token expiry: 24 hours  
Refresh token: 7 days

---

## Database Architecture

### Tables by Schema Group

**users:** users, addresses  
**catalog:** books, authors, publishers, categories, book_authors (join), book_categories (join), book_formats  
**shopping:** carts, cart_items, wishlists, wishlist_items, coupons  
**orders:** orders, order_items, order_addresses  
**payments:** payments  
**shipping:** shipments, shipment_events  
**reviews:** reviews

### Common Audit Fields (BaseEntity)

All tables include:
- `created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()`
- `updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()`
- `created_by UUID`
- `updated_by UUID`
- `version INTEGER NOT NULL DEFAULT 0` (optimistic locking)
- `deleted_at TIMESTAMP WITH TIME ZONE` (soft delete)

---

## Deployment Architecture

### Local Development

```
Developer Machine
├── PostgreSQL (port 5432)
│   └── Database: book_worm
├── Spring Boot Backend (port 8080)
│   └── Flyway migrations on startup
└── React Frontend (port 5173, Vite dev server)
    └── Proxies /api calls to :8080
```

### Docker Compose (Local Container)

```yaml
services:
  postgres:
    image: postgres:16
    port: 5432
  
  backend:
    build: ./backend
    port: 8080
    depends_on: postgres
  
  frontend:
    build: ./frontend
    port: 3000
    depends_on: backend
```

### AWS Target Architecture (Optional)

```
Internet → AWS App Runner (Backend)
                │
                ├── Amazon ECR (Container images)
                ├── Amazon RDS PostgreSQL
                ├── AWS Secrets Manager (credentials)
                └── Amazon CloudWatch (logs & metrics)

Frontend → Amazon S3 + CloudFront (Static hosting)
```

---

## API Design Principles

1. **REST Level 2+:** Resources, HTTP verbs, status codes
2. **JSON everywhere:** `Content-Type: application/json`
3. **Pagination:** Cursor or page-based (`page`, `size`, `sort`)
4. **Error format:** RFC 7807 Problem Details
5. **Versioning:** URI prefix `/api/v1/`
6. **Authentication:** `Authorization: Bearer <JWT>`
7. **Idempotency:** PUT is idempotent; POST is not
8. **Filtering:** Query parameters (`?category=fantasy&minPrice=10`)

### Standard Error Response

```json
{
  "type": "https://bookworm.com/errors/not-found",
  "title": "Book Not Found",
  "status": 404,
  "detail": "No book found with id: abc-123",
  "instance": "/api/v1/books/abc-123",
  "timestamp": "2026-12-11T13:00:00Z"
}
```

---

## Cross-Cutting Concerns

### Logging
- Structured JSON logging (Logback)
- Correlation ID on every request
- Log levels: ERROR for exceptions, INFO for business events, DEBUG for queries

### Exception Handling
- `@ControllerAdvice` global handler
- Business exceptions (typed)
- Validation exceptions (field-level errors)
- Security exceptions (401, 403)

### Validation
- Bean Validation (Jakarta Validation annotations)
- Custom validators where needed
- Validation at controller boundary (DTOs)
- Domain invariants enforced in services

### Transactions
- `@Transactional` on service methods
- Read-only transactions for queries
- Explicit rollback on business exceptions
- Optimistic locking for concurrent updates

---

**Version:** 1.0  
**Status:** Draft - Pending Review
