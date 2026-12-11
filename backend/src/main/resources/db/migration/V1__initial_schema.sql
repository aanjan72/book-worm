-- =============================================================================
-- V1__initial_schema.sql
-- Book Worm full database schema
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- =============================================================================
-- USERS
-- =============================================================================

CREATE TABLE users (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    email           VARCHAR(255)    UNIQUE,
    phone_number    VARCHAR(20)     UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    role            VARCHAR(20)     NOT NULL DEFAULT 'CUSTOMER',
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    version         INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by      UUID,
    updated_by      UUID,
    deleted_at      TIMESTAMPTZ,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT chk_users_email_or_phone CHECK (email IS NOT NULL OR phone_number IS NOT NULL)
);

CREATE INDEX idx_users_email       ON users(email)        WHERE deleted_at IS NULL;
CREATE INDEX idx_users_phone       ON users(phone_number) WHERE deleted_at IS NULL;

-- =============================================================================
-- ADDRESSES
-- =============================================================================

CREATE TABLE addresses (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    user_id         UUID            NOT NULL,
    label           VARCHAR(50),
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    address_line1   VARCHAR(255)    NOT NULL,
    address_line2   VARCHAR(255),
    city            VARCHAR(100)    NOT NULL,
    state           VARCHAR(100)    NOT NULL,
    postal_code     VARCHAR(20)     NOT NULL,
    country         VARCHAR(100)    NOT NULL DEFAULT 'India',
    phone           VARCHAR(20)     NOT NULL,
    email           VARCHAR(255),
    is_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    version         INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by      UUID,
    updated_by      UUID,
    deleted_at      TIMESTAMPTZ,
    CONSTRAINT pk_addresses PRIMARY KEY (id),
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_addresses_user ON addresses(user_id) WHERE deleted_at IS NULL;

-- =============================================================================
-- CATEGORIES
-- =============================================================================

CREATE TABLE categories (
    id          UUID            NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(100)    NOT NULL,
    slug        VARCHAR(100)    NOT NULL,
    description TEXT,
    parent_id   UUID,
    sort_order  INTEGER         NOT NULL DEFAULT 0,
    version     INTEGER         NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by  UUID,
    updated_by  UUID,
    deleted_at  TIMESTAMPTZ,
    CONSTRAINT pk_categories     PRIMARY KEY (id),
    CONSTRAINT uq_categories_slug UNIQUE (slug),
    CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id) REFERENCES categories(id)
);

-- =============================================================================
-- AUTHORS
-- =============================================================================

CREATE TABLE authors (
    id          UUID            NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(255)    NOT NULL,
    biography   TEXT,
    photo_url   VARCHAR(500),
    version     INTEGER         NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by  UUID,
    updated_by  UUID,
    deleted_at  TIMESTAMPTZ,
    CONSTRAINT pk_authors PRIMARY KEY (id)
);

-- =============================================================================
-- PUBLISHERS
-- =============================================================================

CREATE TABLE publishers (
    id          UUID            NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(255)    NOT NULL,
    description TEXT,
    website     VARCHAR(500),
    version     INTEGER         NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by  UUID,
    updated_by  UUID,
    deleted_at  TIMESTAMPTZ,
    CONSTRAINT pk_publishers PRIMARY KEY (id)
);

-- =============================================================================
-- BOOKS
-- =============================================================================

CREATE TABLE books (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    title           VARCHAR(500)    NOT NULL,
    subtitle        VARCHAR(500),
    publisher_id    UUID,
    description     TEXT,
    language        VARCHAR(50)     NOT NULL DEFAULT 'English',
    isbn            VARCHAR(20)     UNIQUE,
    page_count      INTEGER,
    published_date  DATE,
    cover_image_url VARCHAR(500),
    average_rating  NUMERIC(3,2)    NOT NULL DEFAULT 0.00,
    total_reviews   INTEGER         NOT NULL DEFAULT 0,
    total_sales     INTEGER         NOT NULL DEFAULT 0,
    is_available    BOOLEAN         NOT NULL DEFAULT TRUE,
    version         INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by      UUID,
    updated_by      UUID,
    deleted_at      TIMESTAMPTZ,
    CONSTRAINT pk_books         PRIMARY KEY (id),
    CONSTRAINT fk_books_publisher FOREIGN KEY (publisher_id) REFERENCES publishers(id)
);

CREATE INDEX idx_books_publisher  ON books(publisher_id);
CREATE INDEX idx_books_available  ON books(is_available) WHERE deleted_at IS NULL;
CREATE INDEX idx_books_title_fts  ON books USING gin(to_tsvector('english', title));

-- =============================================================================
-- BOOK FORMATS
-- =============================================================================

CREATE TABLE book_formats (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    book_id         UUID            NOT NULL,
    format_type     VARCHAR(20)     NOT NULL,
    price           NUMERIC(10,2)   NOT NULL,
    is_available    BOOLEAN         NOT NULL DEFAULT TRUE,
    version         INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_book_formats     PRIMARY KEY (id),
    CONSTRAINT fk_book_formats_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT uq_book_format      UNIQUE (book_id, format_type),
    CONSTRAINT chk_format_type     CHECK (format_type IN ('PAPERBACK', 'EBOOK', 'HARDCOVER', 'AUDIOBOOK'))
);

-- =============================================================================
-- BOOK ↔ AUTHOR (join)
-- =============================================================================

CREATE TABLE book_authors (
    book_id     UUID    NOT NULL,
    author_id   UUID    NOT NULL,
    sort_order  INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT pk_book_authors     PRIMARY KEY (book_id, author_id),
    CONSTRAINT fk_book_authors_book   FOREIGN KEY (book_id)   REFERENCES books(id),
    CONSTRAINT fk_book_authors_author FOREIGN KEY (author_id) REFERENCES authors(id)
);

-- =============================================================================
-- BOOK ↔ CATEGORY (join)
-- =============================================================================

CREATE TABLE book_categories (
    book_id     UUID NOT NULL,
    category_id UUID NOT NULL,
    CONSTRAINT pk_book_categories         PRIMARY KEY (book_id, category_id),
    CONSTRAINT fk_book_categories_book    FOREIGN KEY (book_id)     REFERENCES books(id),
    CONSTRAINT fk_book_categories_cat     FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- =============================================================================
-- COUPONS
-- =============================================================================

CREATE TABLE coupons (
    id                      UUID            NOT NULL DEFAULT gen_random_uuid(),
    code                    VARCHAR(50)     NOT NULL,
    description             VARCHAR(500),
    discount_type           VARCHAR(20)     NOT NULL,
    discount_value          NUMERIC(10,2)   NOT NULL,
    min_order_value         NUMERIC(10,2)   NOT NULL DEFAULT 0,
    max_usage_count         INTEGER,
    current_usage_count     INTEGER         NOT NULL DEFAULT 0,
    expires_at              TIMESTAMPTZ,
    is_active               BOOLEAN         NOT NULL DEFAULT TRUE,
    version                 INTEGER         NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by              UUID,
    updated_by              UUID,
    deleted_at              TIMESTAMPTZ,
    CONSTRAINT pk_coupons      PRIMARY KEY (id),
    CONSTRAINT uq_coupons_code UNIQUE (code),
    CONSTRAINT chk_discount_type CHECK (discount_type IN ('PERCENTAGE', 'FIXED_AMOUNT'))
);

-- =============================================================================
-- CARTS
-- =============================================================================

CREATE TABLE carts (
    id          UUID            NOT NULL DEFAULT gen_random_uuid(),
    user_id     UUID,
    session_id  VARCHAR(255),
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    version     INTEGER         NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_carts       PRIMARY KEY (id),
    CONSTRAINT fk_carts_user  FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_cart_status CHECK (status IN ('ACTIVE', 'CHECKED_OUT', 'ABANDONED'))
);

CREATE INDEX idx_carts_user    ON carts(user_id)    WHERE status = 'ACTIVE';
CREATE INDEX idx_carts_session ON carts(session_id) WHERE status = 'ACTIVE';

-- =============================================================================
-- CART ITEMS
-- =============================================================================

CREATE TABLE cart_items (
    id                  UUID            NOT NULL DEFAULT gen_random_uuid(),
    cart_id             UUID            NOT NULL,
    book_id             UUID            NOT NULL,
    format_id           UUID            NOT NULL,
    quantity            INTEGER         NOT NULL,
    price_at_addition   NUMERIC(10,2)   NOT NULL,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_cart_items      PRIMARY KEY (id),
    CONSTRAINT fk_cart_items_cart   FOREIGN KEY (cart_id)   REFERENCES carts(id),
    CONSTRAINT fk_cart_items_book   FOREIGN KEY (book_id)   REFERENCES books(id),
    CONSTRAINT fk_cart_items_format FOREIGN KEY (format_id) REFERENCES book_formats(id),
    CONSTRAINT uq_cart_book_format  UNIQUE (cart_id, book_id, format_id),
    CONSTRAINT chk_cart_item_qty    CHECK (quantity >= 1)
);

-- =============================================================================
-- WISHLISTS
-- =============================================================================

CREATE TABLE wishlists (
    id          UUID            NOT NULL DEFAULT gen_random_uuid(),
    user_id     UUID            NOT NULL,
    name        VARCHAR(100)    NOT NULL DEFAULT 'My Wishlist',
    version     INTEGER         NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_wishlists      PRIMARY KEY (id),
    CONSTRAINT fk_wishlists_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- =============================================================================
-- WISHLIST ITEMS
-- =============================================================================

CREATE TABLE wishlist_items (
    id              UUID        NOT NULL DEFAULT gen_random_uuid(),
    wishlist_id     UUID        NOT NULL,
    book_id         UUID        NOT NULL,
    added_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_wishlist_items           PRIMARY KEY (id),
    CONSTRAINT fk_wishlist_items_wishlist  FOREIGN KEY (wishlist_id) REFERENCES wishlists(id),
    CONSTRAINT fk_wishlist_items_book      FOREIGN KEY (book_id)     REFERENCES books(id),
    CONSTRAINT uq_wishlist_book            UNIQUE (wishlist_id, book_id)
);

-- =============================================================================
-- ORDERS
-- =============================================================================

CREATE TABLE orders (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    user_id         UUID            NOT NULL,
    order_number    VARCHAR(20)     NOT NULL,
    status          VARCHAR(20)     NOT NULL DEFAULT 'PLACED',
    subtotal        NUMERIC(10,2)   NOT NULL,
    tax_amount      NUMERIC(10,2)   NOT NULL DEFAULT 0,
    shipping_charge NUMERIC(10,2)   NOT NULL DEFAULT 0,
    discount_amount NUMERIC(10,2)   NOT NULL DEFAULT 0,
    total_amount    NUMERIC(10,2)   NOT NULL,
    coupon_id       UUID,
    coupon_code     VARCHAR(50),
    placed_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    cancelled_at    TIMESTAMPTZ,
    notes           TEXT,
    version         INTEGER         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_orders          PRIMARY KEY (id),
    CONSTRAINT uq_order_number    UNIQUE (order_number),
    CONSTRAINT fk_orders_user     FOREIGN KEY (user_id)    REFERENCES users(id),
    CONSTRAINT fk_orders_coupon   FOREIGN KEY (coupon_id)  REFERENCES coupons(id),
    CONSTRAINT chk_order_status   CHECK (status IN ('PLACED','PROCESSING','SHIPPED','DELIVERED','CANCELLED'))
);

CREATE INDEX idx_orders_user     ON orders(user_id);
CREATE INDEX idx_orders_status   ON orders(status);
CREATE INDEX idx_orders_placed   ON orders(placed_at DESC);

-- =============================================================================
-- ORDER ITEMS
-- =============================================================================

CREATE TABLE order_items (
    id                  UUID            NOT NULL DEFAULT gen_random_uuid(),
    order_id            UUID            NOT NULL,
    book_id             UUID            NOT NULL,
    format_id           UUID            NOT NULL,
    title_snapshot      VARCHAR(500)    NOT NULL,
    author_snapshot     VARCHAR(500)    NOT NULL,
    format_snapshot     VARCHAR(20)     NOT NULL,
    price               NUMERIC(10,2)   NOT NULL,
    quantity            INTEGER         NOT NULL,
    subtotal            NUMERIC(10,2)   NOT NULL,
    estimated_delivery  DATE,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_order_items         PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order   FOREIGN KEY (order_id)  REFERENCES orders(id),
    CONSTRAINT fk_order_items_book    FOREIGN KEY (book_id)   REFERENCES books(id),
    CONSTRAINT fk_order_items_format  FOREIGN KEY (format_id) REFERENCES book_formats(id)
);

-- =============================================================================
-- ORDER ADDRESSES
-- =============================================================================

CREATE TABLE order_addresses (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    order_id        UUID            NOT NULL,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    address_line1   VARCHAR(255)    NOT NULL,
    address_line2   VARCHAR(255),
    city            VARCHAR(100)    NOT NULL,
    state           VARCHAR(100)    NOT NULL,
    postal_code     VARCHAR(20)     NOT NULL,
    country         VARCHAR(100)    NOT NULL,
    phone           VARCHAR(20)     NOT NULL,
    email           VARCHAR(255),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_order_addresses        PRIMARY KEY (id),
    CONSTRAINT fk_order_addresses_order  FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT uq_order_address          UNIQUE (order_id)
);

-- =============================================================================
-- PAYMENTS
-- =============================================================================

CREATE TABLE payments (
    id                      UUID            NOT NULL DEFAULT gen_random_uuid(),
    order_id                UUID            NOT NULL,
    method                  VARCHAR(20)     NOT NULL,
    status                  VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    amount                  NUMERIC(10,2)   NOT NULL,
    transaction_reference   VARCHAR(100),
    processed_at            TIMESTAMPTZ,
    version                 INTEGER         NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_payments         PRIMARY KEY (id),
    CONSTRAINT fk_payments_order   FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT uq_payment_order    UNIQUE (order_id),
    CONSTRAINT chk_payment_method  CHECK (method IN ('CREDIT_CARD','DEBIT_CARD','UPI','WALLET')),
    CONSTRAINT chk_payment_status  CHECK (status IN ('PENDING','SUCCESS','FAILED','REFUNDED'))
);

-- =============================================================================
-- SHIPMENTS
-- =============================================================================

CREATE TABLE shipments (
    id                  UUID            NOT NULL DEFAULT gen_random_uuid(),
    order_id            UUID            NOT NULL,
    tracking_number     VARCHAR(100)    UNIQUE,
    carrier             VARCHAR(100)    NOT NULL DEFAULT 'BookWorm Logistics',
    status              VARCHAR(30)     NOT NULL DEFAULT 'PREPARING',
    estimated_delivery  DATE,
    actual_delivery     DATE,
    version             INTEGER         NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_shipments        PRIMARY KEY (id),
    CONSTRAINT fk_shipments_order  FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT uq_shipment_order   UNIQUE (order_id),
    CONSTRAINT chk_shipment_status CHECK (status IN ('PREPARING','DISPATCHED','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED'))
);

-- =============================================================================
-- SHIPMENT EVENTS
-- =============================================================================

CREATE TABLE shipment_events (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    shipment_id     UUID            NOT NULL,
    status          VARCHAR(30)     NOT NULL,
    description     VARCHAR(500),
    location        VARCHAR(255),
    occurred_at     TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_shipment_events          PRIMARY KEY (id),
    CONSTRAINT fk_shipment_events_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(id)
);

CREATE INDEX idx_shipment_events_shipment ON shipment_events(shipment_id);

-- =============================================================================
-- REVIEWS
-- =============================================================================

CREATE TABLE reviews (
    id          UUID        NOT NULL DEFAULT gen_random_uuid(),
    book_id     UUID        NOT NULL,
    user_id     UUID        NOT NULL,
    rating      SMALLINT    NOT NULL,
    title       VARCHAR(255),
    body        TEXT,
    status      VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
    version     INTEGER     NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at  TIMESTAMPTZ,
    CONSTRAINT pk_reviews          PRIMARY KEY (id),
    CONSTRAINT fk_reviews_book     FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT fk_reviews_user     FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_review_user_book UNIQUE (book_id, user_id),
    CONSTRAINT chk_rating          CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT chk_review_status   CHECK (status IN ('PUBLISHED', 'REMOVED'))
);

CREATE INDEX idx_reviews_book ON reviews(book_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_reviews_user ON reviews(user_id);
