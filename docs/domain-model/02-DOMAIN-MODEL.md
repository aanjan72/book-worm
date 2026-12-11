# Domain Model & Event Storming

## Bounded Contexts

The Book Worm domain is divided into six bounded contexts, each owning its data and enforcing its rules.

```
┌─────────────────────────────────────────────────────────────────────┐
│                       BOOK WORM PLATFORM                            │
│                                                                     │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐  ┌──────────────┐  │
│  │  Identity  │  │  Catalog   │  │   Shopping │  │   Orders     │  │
│  │  Context   │  │  Context   │  │   Context  │  │   Context    │  │
│  │            │  │            │  │            │  │              │  │
│  │  User      │  │  Book      │  │  Cart      │  │  Order       │  │
│  │  Auth      │  │  Author    │  │  Wishlist  │  │  Shipment    │  │
│  │  Profile   │  │  Publisher │  │  Coupon    │  │  Tracking    │  │
│  │            │  │  Category  │  │            │  │              │  │
│  └────────────┘  └────────────┘  └────────────┘  └──────────────┘  │
│                                                                     │
│  ┌────────────┐  ┌────────────────────────────────────────────────┐ │
│  │  Payment   │  │            Recommendation Context             │ │
│  │  Context   │  │                                               │ │
│  │            │  │  Personalization, Related Books, Bestsellers  │ │
│  │  Payment   │  │                                               │ │
│  │  Method    │  └────────────────────────────────────────────────┘ │
│  │  Refund    │                                                     │
│  └────────────┘                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 1. Identity Context

### Aggregate: User

**Root Entity:** User

**Entities:**
- User (root)
- Address

**Value Objects:**
- Email
- PhoneNumber
- Password (hashed)
- UserRole (GUEST, CUSTOMER, ADMIN)

**Domain Events:**
- UserRegistered
- UserLoggedIn
- UserLoggedOut
- PasswordChanged
- AddressAdded
- AddressUpdated
- AddressRemoved

**Commands:**
- RegisterUser
- LoginUser
- ChangePassword
- AddAddress
- UpdateAddress
- RemoveAddress

**Read Models:**
- UserProfile
- UserAddressList
- LoginResponse (JWT token)

**State Transitions:**
```
PENDING_VERIFICATION → ACTIVE → SUSPENDED → DEACTIVATED
```

**Invariants:**
- Email or phone number must be unique
- Password must meet strength requirements
- User must have at least one address to checkout

---

## 2. Catalog Context

### Aggregate: Book

**Root Entity:** Book

**Entities:**
- Book (root)
- BookFormat (editions: paperback, eBook, etc.)

**Value Objects:**
- ISBN
- Price
- Language
- Rating (computed)

**Relationships (references by ID):**
- Author(s) — many-to-many
- Publisher — many-to-one
- Category(ies) — many-to-many

### Aggregate: Author

**Root Entity:** Author
- Author bio and books (read-only reference)

### Aggregate: Publisher

**Root Entity:** Publisher
- Publisher details and catalog

### Aggregate: Category

**Root Entity:** Category
- Hierarchical categories (parent-child)

**Domain Events:**
- BookAdded
- BookUpdated
- BookPublished (available for sale)
- BookDiscontinued
- ReviewAdded (integration event from Review context)
- RatingRecalculated

**Commands:**
- AddBook
- UpdateBook
- SetBookFormats
- AssignCategories
- AssignAuthors

**Read Models:**
- BookCard (listing)
- BookDetails (single book view)
- AuthorPage
- PublisherPage
- CategoryBooksPage
- SearchResults

---

## 3. Shopping Context

### Aggregate: Cart

**Root Entity:** Cart

**Entities:**
- CartItem

**Value Objects:**
- CartItemQuantity
- CouponCode

**Domain Events:**
- CartCreated
- ItemAddedToCart
- ItemRemovedFromCart
- ItemQuantityUpdated
- CouponApplied
- CouponRemoved
- CartAbandoned
- CartCheckedOut

**Commands:**
- AddItemToCart
- RemoveItemFromCart
- UpdateItemQuantity
- ApplyCoupon
- RemoveCoupon
- CheckoutCart

**Invariants:**
- Cart item quantity must be ≥ 1
- Cart total recalculated on every mutation
- Coupon validated against business rules
- Cart associated with user (or session for guest)

**State Transitions:**
```
ACTIVE → CHECKED_OUT
ACTIVE → ABANDONED
```

---

### Aggregate: Wishlist

**Root Entity:** Wishlist

**Entities:**
- WishlistItem

**Domain Events:**
- ItemAddedToWishlist
- ItemRemovedFromWishlist
- ItemMovedToCart

**Commands:**
- AddItemToWishlist
- RemoveItemFromWishlist
- MoveItemToCart

---

### Aggregate: Coupon

**Root Entity:** Coupon

**Entities:**
- Coupon

**Value Objects:**
- DiscountType (PERCENTAGE, FIXED_AMOUNT)
- CouponStatus (ACTIVE, EXPIRED, EXHAUSTED)

**Invariants:**
- Coupon code is unique
- Coupon not expired
- Coupon usage count ≤ max usage
- Order total meets minimum order value

---

## 4. Order Context

### Aggregate: Order

**Root Entity:** Order

**Entities:**
- Order (root)
- OrderItem
- OrderAddress (snapshot of delivery address)

**Value Objects:**
- OrderStatus (PLACED, PROCESSING, SHIPPED, DELIVERED, CANCELLED)
- Money (amount + currency)
- TaxBreakdown
- DeliveryEstimate

**Domain Events:**
- OrderPlaced
- OrderConfirmed
- OrderShipped
- OrderDelivered
- OrderCancelled
- OrderCancellationRequested
- CancellationApproved
- CancellationRejected

**Commands:**
- PlaceOrder
- ConfirmOrder
- CancelOrder
- ShipOrder (admin)
- DeliverOrder (admin)

**Read Models:**
- OrderSummary
- OrderDetails
- OrderHistory

**State Transitions:**
```
PLACED → PROCESSING → SHIPPED → DELIVERED
PLACED → CANCELLED (within 48 hours)
PROCESSING → CANCELLED (within 48 hours, before SHIPPED)
SHIPPED → CANCELLED (not permitted)
DELIVERED → CANCELLED (not permitted)
```

**Invariants:**
- Order total = sum(item totals) + tax + shipping - discounts
- Cancellation only within 48 hours of PLACED timestamp
- Cannot cancel orders in SHIPPED or DELIVERED status
- Order items are immutable snapshots at time of placement

---

### Aggregate: Shipment

**Root Entity:** Shipment

**Entities:**
- Shipment (root)
- ShipmentEvent

**Value Objects:**
- TrackingNumber
- ShipmentStatus (PREPARING, DISPATCHED, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED)
- Carrier

**Domain Events:**
- ShipmentCreated
- ShipmentDispatched
- ShipmentInTransit
- ShipmentOutForDelivery
- ShipmentDelivered

---

## 5. Payment Context

### Aggregate: Payment

**Root Entity:** Payment

**Entities:**
- Payment (root)

**Value Objects:**
- PaymentMethod (CREDIT_CARD, DEBIT_CARD, UPI, WALLET)
- PaymentStatus (PENDING, SUCCESS, FAILED, REFUNDED)
- Money

**Domain Events:**
- PaymentInitiated
- PaymentSucceeded
- PaymentFailed
- RefundInitiated
- RefundCompleted

**Commands:**
- InitiatePayment
- ProcessPayment (simulated)
- InitiateRefund

**Invariants:**
- Payment amount must match order total
- Payment is immutable after success
- Refund amount ≤ original payment
- **Payment is simulated** — no real gateway integration

---

## 6. Review Context

### Aggregate: Review

**Root Entity:** Review

**Value Objects:**
- StarRating (1-5)
- ReviewStatus (PUBLISHED, REMOVED)

**Domain Events:**
- ReviewSubmitted
- ReviewPublished
- ReviewRemoved

**Commands:**
- SubmitReview
- RemoveReview (admin)

**Invariants:**
- Rating required (1-5)
- Reviewer must be a registered user
- One review per user per book (enforced at application level)

---

## 7. Recommendation Context

### Read Models Only (no write operations)

**Models:**
- PersonalizedRecommendations (based on order/browse history)
- RelatedBooks (based on categories and authors)
- BestsellerList
- NewReleaseList

**Integration Events Consumed:**
- OrderPlaced (from Order context)
- ItemViewedInCatalog (future)
- ItemAddedToWishlist (from Shopping context)

---

## Entity Relationship Summary

```
User ──< Address
     ──< Order ──< OrderItem >── Book
     ──< Cart   ──< CartItem  >── Book
     ──< Wishlist──< WishlistItem >── Book
     ──< Review >── Book
     ──< Payment >── Order

Book >──< Author
     >──< Publisher
     >──< Category
     ──< BookFormat

Category ──< Category (self-referential, parent-child)

Order ──< OrderItem
      ──  OrderAddress
      ──  Shipment ──< ShipmentEvent
      ──  Payment

Coupon (applied to Cart/Order)
```

---

## Context Map

| Upstream Context | Downstream Context | Relationship |
|-----------------|-------------------|--------------|
| Catalog | Shopping | Catalog is upstream; Cart reads Book data |
| Catalog | Order | Catalog is upstream; Order captures Book snapshot |
| Identity | Shopping | Identity is upstream; Cart linked to User |
| Identity | Order | Identity is upstream; Order linked to User |
| Shopping | Order | Shopping is upstream; Order placed from Cart |
| Order | Payment | Order is upstream; Payment initiated for Order |
| Order | Shipment | Order is upstream; Shipment created for Order |
| Order | Recommendation | Order publishes events consumed by Recommendation |

---

## Ubiquitous Language Glossary

| Term | Definition |
|------|-----------|
| **Book** | A product in the catalog, with one or more formats |
| **Format** | Physical or digital edition of a book (Paperback, eBook, Hardcover, Audiobook) |
| **Cart** | Active shopping basket associated with a user or session |
| **Wishlist** | Named list of books saved by a registered user |
| **Order** | Confirmed purchase, immutable after placement |
| **OrderItem** | Snapshot of a purchased book (price/format frozen at order time) |
| **Shipment** | Physical fulfilment of an order |
| **Payment** | Financial transaction associated with an order |
| **Coupon** | Discount code with rules (amount/percentage, expiry, usage limit) |
| **Review** | User-submitted star rating and text for a book |
| **GUEST** | Unauthenticated user; can browse, cannot purchase |
| **CUSTOMER** | Registered authenticated user; full purchase access |
| **ADMIN** | Platform administrator; catalog and order management access |
| **Buy Again** | Action to reorder items from a past order |
| **Related Reads** | Books recommended based on shared categories or author |
| **Bestsellers** | Books ranked by sales volume in a time period |
| **New Launches** | Books published or added to catalog recently |
| **Tentative Delivery Date** | Estimated delivery shown before order placement |
| **Delivery Estimate** | Delivery date shown on confirmed order |

---

**Version:** 1.0  
**Status:** Draft - Pending Review
