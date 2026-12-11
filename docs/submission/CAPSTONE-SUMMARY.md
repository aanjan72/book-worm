# Book Worm — Capstone Summary

Book Worm is a full-stack e-commerce bookstore built for the IBM Applied AI Specialist capstone. The application was developed spec-driven with AWS Kiro as the Agentic IDE: requirements and acceptance criteria were produced before any implementation code was written.

## Technology

- **Backend**: Spring Boot 3.4, Spring Security with JWT authentication and RBAC (GUEST, CUSTOMER, ADMIN), Flyway migrations, Springdoc OpenAPI 3.1.
- **Frontend**: React 18 with Vite, covering all IBM customer journey steps.
- **Database**: PostgreSQL with seed data for books, authors, categories, publishers, and coupons.

## IBM customer journey coverage

| Journey step | Application feature |
| --- | --- |
| Register | `/api/v1/auth/register` with validation and duplicate-email handling |
| Log in | JWT login, token storage, navbar personalisation |
| Browse catalog | Home page sections, category pills, catalog with filters and sorting |
| View product detail | Format selection (Paperback / Ebook / Hardcover), delivery estimate, author bio |
| Related products | Related Reads section driven by category and author overlap |
| Cart | Quantity controls, tax breakdown, coupon application (e.g. WELCOME10) |
| Checkout | Address entry with order summary |
| Payment | Simulated credit card, debit card, UPI, and wallet flows |
| Order confirmation | Order number (BW-…), items, totals, delivery date |
| Order history | Status tracking, cancellation within the 48-hour window |
| Wishlist | Per-user wishlist with add/remove from detail pages |
| Reviews | Star ratings and review text per book |

## Spec-driven Kiro workflow

1. The IBM project brief was provided as context.
2. Kiro generated functional requirements mapped to each IBM journey step.
3. Kiro produced the domain model (bounded contexts), physical data model, and REST API design.
4. Implementation proceeded phase by phase — database schema, authentication, catalog, shopping, orders and payments, shipping, reviews — with gate reviews between phases.
5. PostgreSQL was provisioned locally, Flyway migrations were applied, and the application was started and verified.

## Repository layout

- `docs/requirements`, `docs/architecture`, `docs/domain-model`, `docs/database`, `docs/api` — planning and design documents.
- `backend/src/main/java/com/bookworm/` — catalog, user, shopping, order, payment, shipping, and review modules.
- `frontend/src/` — React storefront pages and components.
- `docs/submission/` — readiness checklist, manager review video outline, and this summary.
