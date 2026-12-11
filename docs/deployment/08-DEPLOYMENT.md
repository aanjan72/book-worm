# Deployment Guide

## Local Development Setup

### Prerequisites
- Java 21+
- Maven 3.9+
- Node.js 20+
- Docker Desktop (for PostgreSQL container)

### Step 1: Start PostgreSQL

```bash
docker run -d \
  --name bookworm-postgres \
  -e POSTGRES_DB=book_worm \
  -e POSTGRES_USER=bookworm \
  -e POSTGRES_PASSWORD=bookworm_dev \
  -p 5432:5432 \
  postgres:16
```

Or use Docker Compose:
```bash
docker-compose up -d postgres
```

### Step 2: Configure Backend

`backend/src/main/resources/application.properties`:
```properties
spring.application.name=book-worm
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/book_worm
spring.datasource.username=bookworm
spring.datasource.password=bookworm_dev
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

bookworm.jwt.secret=your-256-bit-secret-here
bookworm.jwt.expiration-ms=86400000
bookworm.jwt.refresh-expiration-ms=604800000

springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

### Step 3: Run Backend

```bash
cd backend
mvn clean install -DskipTests
mvn spring-boot:run
```

Flyway runs migrations on startup. API available at http://localhost:8080.

### Step 4: Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend available at http://localhost:5173.

---

## Docker Compose (Full Stack)

`docker-compose.yml` will be created in Phase 8:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: book_worm
      POSTGRES_USER: bookworm
      POSTGRES_PASSWORD: bookworm_dev
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U bookworm -d book_worm"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/book_worm
      SPRING_DATASOURCE_USERNAME: bookworm
      SPRING_DATASOURCE_PASSWORD: bookworm_dev
      BOOKWORM_JWT_SECRET: ${JWT_SECRET}
    depends_on:
      postgres:
        condition: service_healthy

  frontend:
    build: ./frontend
    ports:
      - "3000:80"
    depends_on:
      - backend

volumes:
  postgres_data:
```

```bash
docker-compose up --build
```

---

## AWS Target Architecture (Optional — Phase 8)

```
                    ┌─────────────────────┐
Internet ──────────→│  AWS App Runner     │
                    │  (Backend)          │
                    │  Port 8080          │
                    └──────────┬──────────┘
                               │
              ┌────────────────┼──────────────────┐
              │                │                   │
    ┌─────────▼──────┐  ┌──────▼───────┐  ┌───────▼─────┐
    │ Amazon ECR     │  │ Amazon RDS   │  │ AWS Secrets │
    │ (Docker images)│  │ PostgreSQL   │  │ Manager     │
    └────────────────┘  └──────────────┘  └─────────────┘
              │
    ┌─────────▼──────────────────────────┐
    │ Amazon CloudWatch                  │
    │ (Logs, Metrics, Alarms)            │
    └────────────────────────────────────┘

Frontend:
    ┌──────────────────────────────────────┐
    │ Amazon S3 + CloudFront               │
    │ (Static React build)                 │
    └──────────────────────────────────────┘
```

### AWS Services

| Service | Purpose | Notes |
|---------|---------|-------|
| App Runner | Backend container hosting | Auto-scales, HTTPS included |
| ECR | Docker image registry | Store backend image |
| RDS PostgreSQL | Managed database | db.t3.micro for capstone |
| Secrets Manager | Store DB credentials, JWT secret | Referenced by App Runner |
| CloudWatch | Logs and metrics | App Runner auto-integrated |
| S3 + CloudFront | Frontend static hosting | Build React app, upload to S3 |

### Cost Estimate (Approximate Monthly)

| Service | Approximate Cost |
|---------|-----------------|
| App Runner (1 vCPU, 2GB) | ~$15-25/month |
| RDS PostgreSQL (db.t3.micro) | ~$15-20/month |
| ECR (1GB storage) | ~$0.10/month |
| Secrets Manager (2 secrets) | ~$0.80/month |
| CloudWatch (basic) | ~$0-2/month |
| S3 + CloudFront | ~$0-5/month |
| **Total** | **~$30-55/month** |

*Stop instances when not in use for capstone demo to minimize cost.*

---

## CI/CD Pipeline (GitHub Actions)

`.github/workflows/ci.yml` to be created in Phase 8:

```yaml
name: CI/CD Pipeline

on:
  push:
    branches: [main, develop, feature/*]
  pull_request:
    branches: [main, develop]

jobs:
  backend-test:
    runs-on: ubuntu-latest
    services:
      postgres:
        image: postgres:16
        env:
          POSTGRES_DB: book_worm_test
          POSTGRES_USER: test
          POSTGRES_PASSWORD: test
        ports: ["5432:5432"]
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '21', distribution: 'temurin' }
      - name: Run tests
        run: cd backend && mvn clean test

  frontend-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with: { node-version: '20' }
      - run: cd frontend && npm ci && npm test

  docker-build:
    needs: [backend-test, frontend-test]
    if: github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Build backend image
        run: docker build -t bookworm-backend ./backend
      - name: Build frontend image
        run: docker build -t bookworm-frontend ./frontend
      # AWS ECR push steps added in Phase 8
```

---

**Version:** 1.0  
**Status:** Draft - Phase 8 not yet started
