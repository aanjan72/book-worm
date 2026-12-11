# Physical Data Model

## Design Principles

- **Normal Form:** Third Normal Form (3NF)
- **Primary Keys:** UUID (uuid_generate_v4())
- **Audit Columns:** created_at, updated_at, created_by, updated_by on all tables
- **Soft Delete:** deleted_at nullable timestamp
- **Optimistic Locking:** version integer column
- **Timestamps:** `TIMESTAMP WITH TIME ZONE` throughout

---

## Entity Relationship Diagram (Textual)

```
users ──────────────────┐
  id (PK)               │
  email                 │
  phone_number          │
  password_hash         │
  first_name            │
  last_name             │   users ─< addresses
  role                  │        id (PK)
  is_active             │        user_id (FK)
  ...audit fields       │        address_line1
                        │        city, state, country...
                        │
                        │
users ─< orders ──────────────────────────────────
              id (PK)
              user_id (FK → users)
              order_number (unique)
              status
              subtotal, tax, shipping_charge, discount_total, total_amount
              coupon_id (FK → coupons)
              placed_at, cancelled_at
              ...audit fields
                │
                ├─< order_items
                │      id (PK)
                │      order_id (FK)
                │      book_id (FK → books)
                │      format_id (FK → book_formats)
                │      title_snapshot, author_snapshot
                │      price_snapshot, quantity
                │
                ├── order_addresses (1:1)
                │      id (PK)
                │      order_id (FK)
                │      first_name, last_name, address, city...
                │
                ├── payments (1:1)
                │      id (PK)
                │      order_id (FK)
                │      method, status, amount
                │      processed_at
                │
                └── shipments (1:1)
                       id (PK)
                       order_id (FK)
                       tracking_number
                       carrier, status
                       estimated_delivery
                       ─< shipment_events
                              id (PK)
                              shipment_id (FK)
                              status, description, occurred_at


books ─────────────────────────────────────────────
  id (PK)
  title
  subtitle
  publisher_id (FK → publishers)
  description
  language
  isbn
  page_count
  published_date
  cover_image_url
  average_rating
  total_reviews
  total_sales
  is_available
  ...audit fields
    │
    ├─>─ book_authors (join table)
    │       book_id (FK)
    │       author_id (FK)
    │
    ├─>─ book_categories (join table)
    │       book_id (FK)
    │       category_id (FK)
    │
    └─< book_formats
            id (PK)
            book_id (FK)
            format_type (PAPERBACK, EBOOK, HARDCOVER, AUDIOBOOK)
            price
            is_available


authors
  id (PK)
  name, biography, photo_url
  ...audit fields

publishers
  id (PK)
  name, description, website
  ...audit fields

categories
  id (PK)
  name, slug
  parent_id (FK → categories, self-ref)
  ...audit fields


carts ─────────────────────────────────────────────
  id (PK)
  user_id (FK → users, nullable for guest)
  session_id (for guest)
  status (ACTIVE, CHECKED_OUT, ABANDONED)
  ...audit fields
    │
    └─< cart_items
            id (PK)
            cart_id (FK)
            book_id (FK → books)
            format_id (FK → book_formats)
            quantity
            price_at_addition


wishlists ─────────────────────────────────────────
  id (PK)
  user_id (FK → users)
  name
  ...audit fields
    │
    └─< wishlist_items
            id (PK)
            wishlist_id (FK)
            book_id (FK → books)
            added_at


coupons
  id (PK)
  code (unique)
  description
  discount_type (PERCENTAGE, FIXED_AMOUNT)
  discount_value
  min_order_value
  max_usage_count
  current_usage_count
  expires_at
  is_active
  ...audit fields


reviews
  id (PK)
  book_id (FK → books)
  user_id (FK → users)
  rating (1-5)
  title
  body
  status (PUBLISHED, REMOVED)
  ...audit fields
```

---

## Table Definitions

### Table: users

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK, DEFAULT gen_random_uuid() |
| email | VARCHAR(255) | UNIQUE, NOT NULL (or phone required) |
| phone_number | VARCHAR(20) | UNIQUE |
| password_hash | VARCHAR(255) | NOT NULL |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| role | VARCHAR(20) | NOT NULL DEFAULT 'CUSTOMER' |
| is_active | BOOLEAN | NOT NULL DEFAULT TRUE |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| deleted_at | TIMESTAMPTZ | NULL |

**Indexes:**
- `idx_users_email` ON users(email)
- `idx_users_phone` ON users(phone_number)

---

### Table: addresses

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK → users(id), NOT NULL |
| label | VARCHAR(50) | (e.g., Home, Work) |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| address_line1 | VARCHAR(255) | NOT NULL |
| address_line2 | VARCHAR(255) | |
| city | VARCHAR(100) | NOT NULL |
| state | VARCHAR(100) | NOT NULL |
| postal_code | VARCHAR(20) | NOT NULL |
| country | VARCHAR(100) | NOT NULL DEFAULT 'India' |
| phone | VARCHAR(20) | NOT NULL |
| email | VARCHAR(255) | |
| is_default | BOOLEAN | NOT NULL DEFAULT FALSE |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| deleted_at | TIMESTAMPTZ | NULL |

---

### Table: categories

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| name | VARCHAR(100) | NOT NULL |
| slug | VARCHAR(100) | UNIQUE NOT NULL |
| description | TEXT | |
| parent_id | UUID | FK → categories(id), NULL for root |
| sort_order | INTEGER | DEFAULT 0 |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| deleted_at | TIMESTAMPTZ | NULL |

---

### Table: authors

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| name | VARCHAR(255) | NOT NULL |
| biography | TEXT | |
| photo_url | VARCHAR(500) | |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| deleted_at | TIMESTAMPTZ | NULL |

---

### Table: publishers

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| name | VARCHAR(255) | NOT NULL |
| description | TEXT | |
| website | VARCHAR(500) | |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| deleted_at | TIMESTAMPTZ | NULL |

---

### Table: books

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| title | VARCHAR(500) | NOT NULL |
| subtitle | VARCHAR(500) | |
| publisher_id | UUID | FK → publishers(id) |
| description | TEXT | |
| language | VARCHAR(50) | NOT NULL DEFAULT 'English' |
| isbn | VARCHAR(20) | UNIQUE |
| page_count | INTEGER | |
| published_date | DATE | |
| cover_image_url | VARCHAR(500) | |
| average_rating | NUMERIC(3,2) | DEFAULT 0.00 |
| total_reviews | INTEGER | DEFAULT 0 |
| total_sales | INTEGER | DEFAULT 0 |
| is_available | BOOLEAN | NOT NULL DEFAULT TRUE |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| deleted_at | TIMESTAMPTZ | NULL |

**Indexes:**
- `idx_books_title` GIN index on to_tsvector('english', title)
- `idx_books_publisher` ON books(publisher_id)
- `idx_books_available` ON books(is_available)

---

### Table: book_formats

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| book_id | UUID | FK → books(id) NOT NULL |
| format_type | VARCHAR(20) | NOT NULL (PAPERBACK, EBOOK, HARDCOVER, AUDIOBOOK) |
| price | NUMERIC(10,2) | NOT NULL |
| is_available | BOOLEAN | NOT NULL DEFAULT TRUE |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

**Constraints:**
- `uq_book_format` UNIQUE(book_id, format_type)

---

### Table: book_authors (join table)

| Column | Type | Constraints |
|--------|------|-------------|
| book_id | UUID | FK → books(id) |
| author_id | UUID | FK → authors(id) |
| sort_order | INTEGER | DEFAULT 0 |

**PK:** (book_id, author_id)

---

### Table: book_categories (join table)

| Column | Type | Constraints |
|--------|------|-------------|
| book_id | UUID | FK → books(id) |
| category_id | UUID | FK → categories(id) |

**PK:** (book_id, category_id)

---

### Table: carts

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK → users(id), NULL for guest |
| session_id | VARCHAR(255) | for guest carts |
| status | VARCHAR(20) | NOT NULL DEFAULT 'ACTIVE' |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: cart_items

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| cart_id | UUID | FK → carts(id) NOT NULL |
| book_id | UUID | FK → books(id) NOT NULL |
| format_id | UUID | FK → book_formats(id) NOT NULL |
| quantity | INTEGER | NOT NULL CHECK(quantity >= 1) |
| price_at_addition | NUMERIC(10,2) | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

**Constraints:**
- `uq_cart_book_format` UNIQUE(cart_id, book_id, format_id)

---

### Table: wishlists

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK → users(id) NOT NULL |
| name | VARCHAR(100) | NOT NULL DEFAULT 'My Wishlist' |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: wishlist_items

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| wishlist_id | UUID | FK → wishlists(id) NOT NULL |
| book_id | UUID | FK → books(id) NOT NULL |
| added_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: coupons

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| code | VARCHAR(50) | UNIQUE NOT NULL |
| description | VARCHAR(500) | |
| discount_type | VARCHAR(20) | NOT NULL (PERCENTAGE, FIXED_AMOUNT) |
| discount_value | NUMERIC(10,2) | NOT NULL |
| min_order_value | NUMERIC(10,2) | DEFAULT 0 |
| max_usage_count | INTEGER | NULL = unlimited |
| current_usage_count | INTEGER | NOT NULL DEFAULT 0 |
| expires_at | TIMESTAMPTZ | NULL = no expiry |
| is_active | BOOLEAN | NOT NULL DEFAULT TRUE |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: orders

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| user_id | UUID | FK → users(id) NOT NULL |
| order_number | VARCHAR(20) | UNIQUE NOT NULL |
| status | VARCHAR(20) | NOT NULL DEFAULT 'PLACED' |
| subtotal | NUMERIC(10,2) | NOT NULL |
| tax_amount | NUMERIC(10,2) | NOT NULL DEFAULT 0 |
| shipping_charge | NUMERIC(10,2) | NOT NULL DEFAULT 0 |
| discount_amount | NUMERIC(10,2) | NOT NULL DEFAULT 0 |
| total_amount | NUMERIC(10,2) | NOT NULL |
| coupon_id | UUID | FK → coupons(id), NULL |
| coupon_code | VARCHAR(50) | snapshot of applied coupon |
| placed_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| cancelled_at | TIMESTAMPTZ | NULL |
| notes | TEXT | |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

**Indexes:**
- `idx_orders_user` ON orders(user_id)
- `idx_orders_status` ON orders(status)
- `idx_orders_placed_at` ON orders(placed_at DESC)

---

### Table: order_items

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| order_id | UUID | FK → orders(id) NOT NULL |
| book_id | UUID | FK → books(id) NOT NULL |
| format_id | UUID | FK → book_formats(id) NOT NULL |
| title_snapshot | VARCHAR(500) | NOT NULL (frozen at order time) |
| author_snapshot | VARCHAR(500) | NOT NULL (frozen at order time) |
| format_snapshot | VARCHAR(20) | NOT NULL (frozen at order time) |
| price | NUMERIC(10,2) | NOT NULL (price at time of order) |
| quantity | INTEGER | NOT NULL |
| subtotal | NUMERIC(10,2) | NOT NULL |
| estimated_delivery | DATE | |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: order_addresses

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| order_id | UUID | FK → orders(id) UNIQUE NOT NULL |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| address_line1 | VARCHAR(255) | NOT NULL |
| address_line2 | VARCHAR(255) | |
| city | VARCHAR(100) | NOT NULL |
| state | VARCHAR(100) | NOT NULL |
| postal_code | VARCHAR(20) | NOT NULL |
| country | VARCHAR(100) | NOT NULL |
| phone | VARCHAR(20) | NOT NULL |
| email | VARCHAR(255) | |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: payments

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| order_id | UUID | FK → orders(id) UNIQUE NOT NULL |
| method | VARCHAR(20) | NOT NULL (CREDIT_CARD, DEBIT_CARD, UPI, WALLET) |
| status | VARCHAR(20) | NOT NULL DEFAULT 'PENDING' |
| amount | NUMERIC(10,2) | NOT NULL |
| transaction_reference | VARCHAR(100) | simulated reference |
| processed_at | TIMESTAMPTZ | |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: shipments

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| order_id | UUID | FK → orders(id) UNIQUE NOT NULL |
| tracking_number | VARCHAR(100) | UNIQUE |
| carrier | VARCHAR(100) | DEFAULT 'BookWorm Logistics' |
| status | VARCHAR(30) | NOT NULL DEFAULT 'PREPARING' |
| estimated_delivery | DATE | |
| actual_delivery | DATE | |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: shipment_events

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| shipment_id | UUID | FK → shipments(id) NOT NULL |
| status | VARCHAR(30) | NOT NULL |
| description | VARCHAR(500) | |
| location | VARCHAR(255) | |
| occurred_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |

---

### Table: reviews

| Column | Type | Constraints |
|--------|------|-------------|
| id | UUID | PK |
| book_id | UUID | FK → books(id) NOT NULL |
| user_id | UUID | FK → users(id) NOT NULL |
| rating | SMALLINT | NOT NULL CHECK(rating BETWEEN 1 AND 5) |
| title | VARCHAR(255) | |
| body | TEXT | |
| status | VARCHAR(20) | NOT NULL DEFAULT 'PUBLISHED' |
| version | INTEGER | NOT NULL DEFAULT 0 |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| updated_at | TIMESTAMPTZ | NOT NULL DEFAULT NOW() |
| deleted_at | TIMESTAMPTZ | NULL |

**Constraints:**
- `uq_review_user_book` UNIQUE(book_id, user_id) — one review per user per book

**Indexes:**
- `idx_reviews_book` ON reviews(book_id) WHERE deleted_at IS NULL
- `idx_reviews_user` ON reviews(user_id)

---

## Flyway Migration File Plan

| File | Contents |
|------|----------|
| V1__initial_schema.sql | Full DDL: all tables, PKs, FKs, indexes, constraints |
| V2__seed_categories.sql | 20 book categories with slugs |
| V3__seed_authors.sql | 10 sample authors |
| V4__seed_publishers.sql | 5 sample publishers |
| V5__seed_books.sql | 30 sample books with formats, authors, categories |
| V6__seed_coupons.sql | 3 sample coupons |
| V7__seed_admin_user.sql | Admin user account |

---

**Version:** 1.0  
**Status:** Draft - Pending Review
