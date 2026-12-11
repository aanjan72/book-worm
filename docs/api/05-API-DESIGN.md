# API Resource Model

## Overview

Base URL: `http://localhost:8080/api/v1`  
Content-Type: `application/json`  
Authentication: `Authorization: Bearer <JWT>`

---

## 1. Authentication

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| POST | `/auth/register` | None | Register new user |
| POST | `/auth/login` | None | Login and receive JWT |
| POST | `/auth/refresh` | Refresh token | Refresh JWT |
| POST | `/auth/logout` | CUSTOMER | Logout (invalidate token) |

### POST /auth/register
**Request:**
```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane.doe@example.com",
  "phoneNumber": "+919876543210",
  "password": "SecurePass123!"
}
```
**Response 201:**
```json
{
  "id": "uuid",
  "email": "jane.doe@example.com",
  "firstName": "Jane",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```
**Errors:** 400 (validation), 409 (email/phone already registered)

### POST /auth/login
**Request:**
```json
{
  "email": "jane.doe@example.com",
  "password": "SecurePass123!"
}
```
**Response 200:**
```json
{
  "accessToken": "eyJ...",
  "refreshToken": "eyJ...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "user": {
    "id": "uuid",
    "email": "jane.doe@example.com",
    "firstName": "Jane",
    "lastName": "Doe",
    "role": "CUSTOMER"
  }
}
```
**Errors:** 401 (invalid credentials), 403 (account suspended)

---

## 2. Users

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/users/me` | CUSTOMER | Get current user profile |
| PUT | `/users/me` | CUSTOMER | Update profile |
| GET | `/users/me/addresses` | CUSTOMER | List saved addresses |
| POST | `/users/me/addresses` | CUSTOMER | Add new address |
| PUT | `/users/me/addresses/{id}` | CUSTOMER | Update address |
| DELETE | `/users/me/addresses/{id}` | CUSTOMER | Delete address |

---

## 3. Categories

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/categories` | None | List all categories |
| GET | `/categories/{id}` | None | Get category details |
| GET | `/categories/{id}/books` | None | Books in category (paginated) |
| POST | `/categories` | ADMIN | Create category |
| PUT | `/categories/{id}` | ADMIN | Update category |
| DELETE | `/categories/{id}` | ADMIN | Delete category |

### GET /categories
**Response 200:**
```json
{
  "categories": [
    {
      "id": "uuid",
      "name": "Science Fiction",
      "slug": "science-fiction",
      "bookCount": 42,
      "children": []
    }
  ]
}
```

---

## 4. Authors

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/authors` | None | List authors (paginated) |
| GET | `/authors/{id}` | None | Author profile |
| GET | `/authors/{id}/books` | None | Author's books (paginated) |
| POST | `/authors` | ADMIN | Create author |
| PUT | `/authors/{id}` | ADMIN | Update author |

---

## 5. Publishers

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/publishers` | None | List publishers (paginated) |
| GET | `/publishers/{id}` | None | Publisher details |
| GET | `/publishers/{id}/books` | None | Publisher's books (paginated) |
| POST | `/publishers` | ADMIN | Create publisher |
| PUT | `/publishers/{id}` | ADMIN | Update publisher |

---

## 6. Books

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/books` | None | List books (paginated, filterable) |
| GET | `/books/{id}` | None | Book details |
| POST | `/books` | ADMIN | Create book |
| PUT | `/books/{id}` | ADMIN | Update book |
| DELETE | `/books/{id}` | ADMIN | Soft-delete book |
| GET | `/books/bestsellers` | None | Bestseller list |
| GET | `/books/new-releases` | None | New releases |
| GET | `/books/{id}/related` | None | Related books |

### GET /books (Query Parameters)

| Parameter | Type | Description |
|-----------|------|-------------|
| q | string | Full-text search query |
| categoryId | UUID | Filter by category |
| authorId | UUID | Filter by author |
| publisherId | UUID | Filter by publisher |
| language | string | Filter by language |
| format | enum | PAPERBACK, EBOOK, HARDCOVER, AUDIOBOOK |
| minPrice | decimal | Minimum price |
| maxPrice | decimal | Maximum price |
| minRating | decimal | Minimum average rating |
| page | int | Page number (0-based, default 0) |
| size | int | Page size (default 20, max 100) |
| sort | string | sort field (e.g., price,asc or rating,desc) |

**Response 200:**
```json
{
  "content": [
    {
      "id": "uuid",
      "title": "Dune",
      "authors": [{"id": "uuid", "name": "Frank Herbert"}],
      "publisher": {"id": "uuid", "name": "Chilton Books"},
      "coverImageUrl": "https://...",
      "language": "English",
      "formats": [
        {"formatType": "PAPERBACK", "price": 12.99, "available": true}
      ],
      "categories": [{"id": "uuid", "name": "Science Fiction"}],
      "averageRating": 4.8,
      "totalReviews": 1203,
      "estimatedDelivery": "2026-12-15"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 350,
  "totalPages": 18
}
```

---

## 7. Search

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/search` | None | Search books, authors, publishers |
| GET | `/search/suggestions` | None | Autocomplete suggestions |

### GET /search?q=dune&type=book

**Response 200:**
```json
{
  "query": "dune",
  "books": { "items": [...], "total": 5 },
  "authors": { "items": [...], "total": 1 },
  "totalResults": 6
}
```

---

## 8. Cart

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/cart` | None* | Get current cart |
| POST | `/cart/items` | None* | Add item to cart |
| PUT | `/cart/items/{itemId}` | None* | Update item quantity |
| DELETE | `/cart/items/{itemId}` | None* | Remove item from cart |
| DELETE | `/cart` | None* | Clear cart |
| POST | `/cart/coupon` | CUSTOMER | Apply coupon |
| DELETE | `/cart/coupon` | CUSTOMER | Remove coupon |

*Guest: session-based cart via cookie/session header. CUSTOMER: persisted to DB.

### POST /cart/items
**Request:**
```json
{
  "bookId": "uuid",
  "formatId": "uuid",
  "quantity": 1
}
```
**Response 200:** Full cart response

### GET /cart
**Response 200:**
```json
{
  "id": "uuid",
  "items": [
    {
      "id": "uuid",
      "book": {
        "id": "uuid",
        "title": "Dune",
        "coverImageUrl": "https://...",
        "authors": [{"name": "Frank Herbert"}]
      },
      "format": "PAPERBACK",
      "quantity": 2,
      "unitPrice": 12.99,
      "subtotal": 25.98,
      "estimatedDelivery": "2026-12-15"
    }
  ],
  "subtotal": 25.98,
  "taxAmount": 2.60,
  "shippingCharge": 0.00,
  "discountAmount": 0.00,
  "coupon": null,
  "total": 28.58
}
```

---

## 9. Wishlist

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/wishlist` | CUSTOMER | Get user's wishlist |
| POST | `/wishlist/items` | CUSTOMER | Add item to wishlist |
| DELETE | `/wishlist/items/{itemId}` | CUSTOMER | Remove from wishlist |
| POST | `/wishlist/items/{itemId}/move-to-cart` | CUSTOMER | Move item to cart |

---

## 10. Orders

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| POST | `/orders` | CUSTOMER | Place order from cart |
| GET | `/orders` | CUSTOMER | List user's orders (paginated) |
| GET | `/orders/{id}` | CUSTOMER | Order details |
| POST | `/orders/{id}/cancel` | CUSTOMER | Cancel order |
| GET | `/orders/admin` | ADMIN | List all orders |
| PUT | `/orders/{id}/status` | ADMIN | Update order status |

### POST /orders
**Request:**
```json
{
  "cartId": "uuid",
  "addressId": "uuid",
  "notes": "Leave at door"
}
```
**Response 201:**
```json
{
  "orderId": "uuid",
  "orderNumber": "BW-20261211-001",
  "status": "PLACED",
  "total": 28.58,
  "placedAt": "2026-12-11T14:00:00Z",
  "estimatedDelivery": "2026-12-15"
}
```

### GET /orders (Query Parameters)

| Parameter | Type | Description |
|-----------|------|-------------|
| status | enum | Filter by order status |
| page | int | Page number |
| size | int | Page size |
| sort | string | placed_at,desc |

---

## 11. Payments

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| POST | `/payments` | CUSTOMER | Initiate payment |
| GET | `/payments/{id}` | CUSTOMER | Get payment status |

### POST /payments
**Request:**
```json
{
  "orderId": "uuid",
  "method": "CREDIT_CARD",
  "cardDetails": {
    "cardNumber": "4111111111111111",
    "nameOnCard": "Jane Doe",
    "expiryMonth": "12",
    "expiryYear": "2028",
    "cvv": "123"
  }
}
```
**Response 200:**
```json
{
  "paymentId": "uuid",
  "orderId": "uuid",
  "status": "SUCCESS",
  "transactionReference": "SIM-20261211-XYZ",
  "amount": 28.58,
  "processedAt": "2026-12-11T14:01:00Z"
}
```
**Note:** Payment is simulated. No real gateway integration.

---

## 12. Shipments

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/shipments/order/{orderId}` | CUSTOMER | Shipment for an order |
| GET | `/shipments/{id}/tracking` | CUSTOMER | Tracking events |

---

## 13. Reviews

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/books/{bookId}/reviews` | None | List reviews for a book |
| POST | `/books/{bookId}/reviews` | CUSTOMER | Submit a review |
| DELETE | `/reviews/{id}` | CUSTOMER/ADMIN | Remove a review |

### POST /books/{bookId}/reviews
**Request:**
```json
{
  "rating": 5,
  "title": "A masterpiece",
  "body": "One of the best books I have ever read."
}
```
**Response 201:**
```json
{
  "id": "uuid",
  "bookId": "uuid",
  "userId": "uuid",
  "reviewerName": "Jane D.",
  "rating": 5,
  "title": "A masterpiece",
  "body": "One of the best books I have ever read.",
  "createdAt": "2026-12-11T14:00:00Z"
}
```

---

## 14. Coupons

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| POST | `/coupons/validate` | CUSTOMER | Validate a coupon code |
| POST | `/coupons` | ADMIN | Create coupon |
| GET | `/coupons` | ADMIN | List all coupons |
| PUT | `/coupons/{id}` | ADMIN | Update coupon |

---

## 15. Recommendations

| Method | URI | Auth | Description |
|--------|-----|------|-------------|
| GET | `/recommendations` | CUSTOMER | Personalized recommendations |
| GET | `/recommendations/popular` | None | Popular/bestseller picks |

---

## Standard HTTP Status Codes Used

| Code | Meaning |
|------|---------|
| 200 OK | Successful read or update |
| 201 Created | Resource created |
| 204 No Content | Successful delete |
| 400 Bad Request | Validation error |
| 401 Unauthorized | Missing or invalid JWT |
| 403 Forbidden | Insufficient role |
| 404 Not Found | Resource not found |
| 409 Conflict | Duplicate resource |
| 422 Unprocessable | Business rule violation |
| 500 Internal Server Error | Unexpected error |

---

## Validation Rules Summary

| Field | Rule |
|-------|------|
| email | Valid email format, max 255 chars |
| password | Min 8 chars, at least 1 upper, 1 lower, 1 digit |
| phoneNumber | E.164 format |
| price | Positive decimal, max 2 decimal places |
| quantity | Integer ≥ 1 |
| rating | Integer 1-5 |
| coupon code | Alphanumeric, 3-20 chars |
| page | Integer ≥ 0 |
| size | Integer 1-100 |

---

**Version:** 1.0  
**Status:** Draft - Pending Review
