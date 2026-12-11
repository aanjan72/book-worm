# Book Worm

Book Worm is a React and Spring Boot bookstore capstone project. It uses PostgreSQL and Flyway, JWT authentication, REST APIs documented with Springdoc, and a simulated payment flow. The capstone materials allow AWS Kiro as an Agentic IDE alternative to IBM Bob.

## Current project contents

- React storefront with catalog, search, book details, cart, checkout, simulated payment, order history, wishlist, and reviews.
- Spring Boot API modules for authentication, users, catalog, carts, coupons, orders, simulated payments, shipment tracking, reviews, and recommendations.
- PostgreSQL schema and sample data managed by seven Flyway migrations.
- Dockerfiles and Compose configuration for the full local stack.
- Springdoc OpenAPI endpoint at `/api-docs` and Swagger UI at `/swagger-ui.html`.
- GitHub Actions workflow for backend and frontend build checks.

See [the capstone readiness checklist](docs/submission/CAPSTONE-READINESS.md), [the ICA test-generation brief](docs/testing/ICA-TEST-GENERATION-PROMPT.md), and [the manager video outline](docs/submission/MANAGER-REVIEW-VIDEO.md).

## Run locally with Docker

Prerequisites: Docker Desktop with Compose enabled. From the repository root:

```bash
docker compose up --build
```

Open the storefront at <http://localhost:3000>, API docs at <http://localhost:8080/swagger-ui.html>, and health at <http://localhost:8080/actuator/health>. The Compose database credentials and JWT secret are for local demonstration only. Set `BOOKWORM_JWT_SECRET` to a private random value before exposing the app beyond localhost.

Stop the services with `docker compose down`. Remove the local database volume only when you intend to erase its data: `docker compose down -v`.

## Run services separately

Prerequisites: Java 21, Maven 3.9+, Node.js 20+, and a PostgreSQL 16 database. Start PostgreSQL with `docker compose up -d postgres`, then run:

```bash
cd backend
mvn spring-boot:run
```

In another terminal:

```bash
cd frontend
npm install
npm run dev
```

The Vite development server is <http://localhost:5173> and proxies `/api` to the backend on port 8080. Override database settings through Spring environment variables when your local PostgreSQL credentials differ.

## Build and checks

```bash
cd backend
mvn clean verify
cd ../frontend
npm ci
npm run build
```

Backend tests use an in-memory H2 database for the context smoke test. The ICA-generated scenario suite and broader integration coverage are separate capstone follow-ups; see the readiness checklist. Do not treat a successful compile as proof of the complete customer journey.

## API documentation

The running service publishes OpenAPI JSON at <http://localhost:8080/api-docs>. Swagger UI is at <http://localhost:8080/swagger-ui.html>. The API design notes are in `docs/api/05-API-DESIGN.md`.

## Demo account

The seed migration creates a local administrator account. Check `backend/src/main/resources/db/migration/V7__seed_admin_user.sql` before use; reset the local database after the demo and do not reuse seeded credentials outside the local environment.

## Capstone submission

The project files support the implementation walkthrough, but the owner still needs to run the app in their environment, generate and review ICA tests, push to their personal GitHub repository, grant manager access, record the demonstration, submit it for manager review, and mark the learning activity complete.


## Live Application

- Backend API: http://localhost:8080
- Frontend: http://localhost:5173
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Health: http://localhost:8080/actuator/health

