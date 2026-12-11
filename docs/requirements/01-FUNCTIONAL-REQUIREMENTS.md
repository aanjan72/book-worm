# Functional Requirements

## 1. User Management & Authentication

### FR-1.1 User Registration
**Priority:** MUST  
**Description:** New users can create an account with email/phone and password.

**Acceptance Criteria:**
- User provides email or phone number
- User creates secure password
- System validates email/phone format
- System ensures unique email/phone
- System creates user account with CUSTOMER role
- System sends confirmation (simulated)

### FR-1.2 User Login
**Priority:** MUST  
**Description:** Registered users authenticate with credentials.

**Acceptance Criteria:**
- User enters email/phone and password
- System validates credentials
- System issues JWT token on success
- System maintains session
- Failed attempts are logged
- System returns appropriate error messages

### FR-1.3 Guest Access
**Priority:** MUST  
**Description:** Guest users can browse without registration.

**Acceptance Criteria:**
- Guest can access home page
- Guest can browse catalog
- Guest can search and filter
- Guest can view product details
- Guest prompted to register at checkout
- Guest can convert to registered user

### FR-1.4 Password Recovery
**Priority:** SHOULD  
**Description:** Users can reset forgotten passwords.

**Acceptance Criteria:**
- User requests password reset by email
- System sends reset token (simulated)
- User provides new password
- System validates token and updates password

## 2. Product Catalog

### FR-2.1 Category Navigation
**Priority:** MUST  
**Description:** Users browse books by categories.

**Categories:**
- Romance, Mystery, Science Fiction, Fantasy
- Historical, Biography, Self-help, Memoir
- Travel, Cooking, Children's, Young Adult
- Comics & Graphic Novels, Poetry, Drama
- Science, Philosophy, Religion, Language Learning

**Acceptance Criteria:**
- System displays category list
- User selects category
- System shows books in selected category
- Supports nested/hierarchical categories

### FR-2.2 Book Listing
**Priority:** MUST  
**Description:** Display books with essential information.

**Book Card Display:**
- Cover image
- Title
- Author(s)
- Format (Paperback, eBook, Hardcover, Audiobook)
- Price
- Brief description
- Categories/tags
- Tentative delivery date
- Rating (average)

**Acceptance Criteria:**
- Books displayed in grid/list layout
- Pagination or infinite scroll
- Responsive design
- Fast loading with image optimization

### FR-2.3 Book Details
**Priority:** MUST  
**Description:** Detailed view of a single book.

**Details Displayed:**
- Full cover images
- Complete title and subtitle
- Author(s) with links
- Publisher
- Description (full)
- Format options
- Language
- ISBN
- Publication date
- Page count
- Price per format
- Average rating and review count
- Sales rank or popularity indicator

**Actions:**
- Add to Cart
- Add to Wishlist
- Select quantity
- Choose format

**Additional Sections:**
- About the Writer
- Customer Reviews
- Related Reads

**Acceptance Criteria:**
- All information displayed correctly
- Actions functional
- Related products shown
- Reviews visible and paginated

### FR-2.4 Search
**Priority:** MUST  
**Description:** Users search for books.

**Search Capabilities:**
- Full-text search across title, author, description
- Keyword matching
- Autocomplete suggestions
- Search history (for registered users)

**Acceptance Criteria:**
- Search bar accessible from all pages
- Results displayed with ranking
- Empty state for no results
- Search works for guest and registered users

### FR-2.5 Filter and Sort
**Priority:** MUST  
**Description:** Users refine book listings.

**Filters:**
- Language
- Format (Paperback, eBook, Hardcover, Audiobook)
- Price range
- Rating
- Publication date range
- Availability

**Sort Options:**
- Relevance
- Price (low to high, high to low)
- Rating (high to low)
- Newest first
- Best selling

**Acceptance Criteria:**
- Filters applied instantly or on submit
- Multiple filters combinable
- Filter state preserved during navigation
- Clear filters option available

### FR-2.6 Author and Publisher Pages
**Priority:** SHOULD  
**Description:** Browse books by author or publisher.

**Acceptance Criteria:**
- Author page shows biography and books
- Publisher page shows catalog
- Navigable from book details
- Sortable and filterable

## 3. Wishlist

### FR-3.1 Add to Wishlist
**Priority:** MUST (for registered users)  
**Description:** Users save books for later.

**Acceptance Criteria:**
- Action available on book card and details
- Book added to user's wishlist
- Visual confirmation provided
- Duplicate handling (already in wishlist)
- Only for registered users

### FR-3.2 View Wishlist
**Priority:** MUST  
**Description:** Users view and manage saved books.

**Acceptance Criteria:**
- Wishlist accessible from navigation
- Books displayed with cover, title, author, price
- Remove from wishlist action
- Move to cart action
- Empty state when no items
- Wishlist count indicator

## 4. Shopping Cart

### FR-4.1 Add to Cart
**Priority:** MUST  
**Description:** Users add books to cart.

**Acceptance Criteria:**
- Action available on book details
- Quantity selectable
- Format selectable (if multiple)
- Book added to cart
- Cart count updated
- Visual confirmation

### FR-4.2 View Cart
**Priority:** MUST  
**Description:** Users review cart contents.

**Cart Display:**
- Book cover, title, author
- Selected format
- Price per unit
- Quantity controls (increase/decrease/remove)
- Subtotal per line item
- Cart summary:
  - Item price total
  - Tax
  - Delivery charges
  - Coupon discount
  - Total amount

**Acceptance Criteria:**
- All cart items displayed
- Quantity changes update totals immediately
- Remove item functionality
- Empty cart state
- Persistent cart for registered users

### FR-4.3 Recommendations in Cart
**Priority:** SHOULD  
**Description:** System recommends items based on order history.

**Acceptance Criteria:**
- Recommendations shown in cart page
- Based on user's past orders
- Relevant to cart contents
- Easily add recommended items

## 5. Checkout & Order

### FR-5.1 Delivery Address
**Priority:** MUST  
**Description:** User provides or selects delivery address.

**Address Fields:**
- First name
- Last name
- Address line 1
- Address line 2 (optional)
- City
- State/Province
- PIN/Postal code
- Country
- Phone number
- Email

**Acceptance Criteria:**
- User enters new address
- User selects saved address (registered users)
- Address validation (format)
- Save address option
- Multiple addresses supported

### FR-5.2 Order Summary
**Priority:** MUST  
**Description:** User reviews order before payment.

**Summary Display:**
- All cart items with quantities
- Delivery address
- Subtotal
- Tax breakdown
- Delivery charges
- Coupon discount (if applied)
- Total payable amount

**Acceptance Criteria:**
- Summary accurate
- Edit cart option
- Change address option
- Proceed to payment

### FR-5.3 Coupon Application
**Priority:** SHOULD  
**Description:** Users apply discount coupons.

**Acceptance Criteria:**
- Coupon code entry field
- System validates coupon
- Discount applied to total
- Coupon rules enforced (min order, expiry, usage limit)
- Remove coupon option
- Error messages for invalid coupons

## 6. Payment

### FR-6.1 Payment Method Selection
**Priority:** MUST  
**Description:** User selects payment method.

**Payment Methods (Simulated):**
- Credit Card
- Debit Card
- UPI
- Wallet

**Acceptance Criteria:**
- All methods displayed
- User selects one method
- Method-specific form displayed

### FR-6.2 Payment Processing
**Priority:** MUST  
**Description:** System processes payment.

**Credit/Debit Card Form:**
- Card number
- Name on card
- Expiry date
- CVV

**Acceptance Criteria:**
- Form validation (format, required fields)
- **Simulated payment** (no real charges)
- Payment success/failure response
- Order created on success
- Error handling on failure

### FR-6.3 Payment Confirmation
**Priority:** MUST  
**Description:** User receives order confirmation.

**Confirmation Display:**
- Success message
- Order ID
- Order details (items, address, total)
- Expected delivery dates
- Continue Shopping action

**Acceptance Criteria:**
- Confirmation screen shown immediately
- Order persisted in database
- Order visible in My Orders
- Confirmation email (simulated)

## 7. Order Management

### FR-7.1 Order History
**Priority:** MUST  
**Description:** Registered users view past orders.

**Acceptance Criteria:**
- My Orders page accessible
- Orders displayed with:
  - Order ID
  - Order date
  - Total amount
  - Status
  - Delivery date
- Order details link
- Sorted by date (newest first)
- Pagination for large history

### FR-7.2 Order Details
**Priority:** MUST  
**Description:** User views details of a specific order.

**Details Displayed:**
- Order ID
- Order date
- Status (Placed, Processing, Shipped, Delivered, Cancelled)
- Items with quantities and prices
- Delivery address
- Payment method
- Subtotal, tax, delivery, total
- Expected/actual delivery date

**Acceptance Criteria:**
- All information accurate
- Track shipment option
- Cancel order option (if eligible)
- Reorder/Buy Again option

### FR-7.3 Buy Again
**Priority:** SHOULD  
**Description:** Quickly reorder from past purchases.

**Acceptance Criteria:**
- Buy Again action on order history
- Items added to cart
- User proceeds to checkout

### FR-7.4 Cancel Order
**Priority:** MUST  
**Description:** User cancels order within 48 hours.

**Acceptance Criteria:**
- Cancel action available within 48 hours of order placement
- Cancellation confirmation prompt
- Order status updated to Cancelled
- Refund initiated (simulated)
- Cancellation confirmation shown

**Assumptions:**
- 48-hour window starts from order placement timestamp
- Only orders in Placed or Processing status can be cancelled
- Cannot cancel if already Shipped

## 8. Reviews & Ratings

### FR-8.1 Submit Review
**Priority:** SHOULD  
**Description:** Registered users review purchased books.

**Review Form:**
- Star rating (1-5)
- Review title
- Review text
- Reviewer name (auto-populated)

**Acceptance Criteria:**
- Review form on book details page
- Only registered users can submit
- Validation (rating required, text optional)
- Review submitted and saved
- Review appears on book page (after approval, if needed)

### FR-8.2 View Reviews
**Priority:** MUST  
**Description:** All users view book reviews.

**Acceptance Criteria:**
- Reviews displayed on book details
- Average rating shown
- Individual reviews with rating, title, text, date
- Pagination or load more
- Helpful/Not Helpful voting (optional)

## 9. Recommendations

### FR-9.1 Personalized Recommendations
**Priority:** SHOULD  
**Description:** System recommends books based on user behavior.

**Recommendation Sources:**
- Order history
- Browsing history
- Wishlist items
- Cart items
- Popular in same categories

**Display Locations:**
- Home page (Recommended for You)
- Book details (Related Reads)
- Cart page

**Acceptance Criteria:**
- Recommendations generated for registered users
- Recommendations relevant and varied
- Generic recommendations for guests (bestsellers, new releases)

### FR-9.2 Bestsellers and New Launches
**Priority:** MUST  
**Description:** Home page highlights popular and new books.

**Sections:**
- Bestsellers this Month
- New Launches

**Acceptance Criteria:**
- Sections displayed on home page
- Books ranked appropriately
- Updated regularly (data-driven)

## 10. Shipping & Tracking

### FR-10.1 Delivery Date Estimation
**Priority:** MUST  
**Description:** System shows tentative delivery date.

**Acceptance Criteria:**
- Delivery date shown on book card
- Delivery date shown in cart
- Delivery date in order confirmation
- Based on availability and shipping address (simulated)

### FR-10.2 Shipment Tracking
**Priority:** SHOULD  
**Description:** User tracks order shipment.

**Tracking Information:**
- Shipment ID
- Carrier
- Current status
- Status history with timestamps
- Expected delivery date

**Acceptance Criteria:**
- Tracking available from order details
- Status updates simulated
- Clear status progression

## 11. Administrative Functions

### FR-11.1 Admin Login
**Priority:** MUST  
**Description:** Admin users authenticate with ADMIN role.

**Acceptance Criteria:**
- Admin login with admin credentials
- ADMIN role assigned
- Access to admin-only APIs

### FR-11.2 Catalog Management
**Priority:** SHOULD  
**Description:** Admins manage books, authors, publishers, categories.

**Capabilities:**
- Add/edit/delete books
- Add/edit/delete authors
- Add/edit/delete publishers
- Add/edit/delete categories

**Acceptance Criteria:**
- CRUD APIs secured with ADMIN role
- Validation on all inputs
- Audit trail of changes

### FR-11.3 Order Management
**Priority:** SHOULD  
**Description:** Admins view and manage orders.

**Capabilities:**
- View all orders
- Update order status
- Process refunds
- Manage shipments

**Acceptance Criteria:**
- Admin-only APIs
- Status transitions validated
- Audit trail maintained

## Non-Functional Requirements

### NFR-1 Security
- Passwords hashed (BCrypt)
- JWT for authentication
- HTTPS for all endpoints
- Role-based access control (GUEST, CUSTOMER, ADMIN)
- Input validation and sanitization
- SQL injection prevention
- XSS prevention

### NFR-2 Performance
- API response time < 500ms (95th percentile)
- Database queries optimized with indexes
- Pagination for large result sets
- Image CDN or optimization
- Connection pooling

### NFR-3 Reliability
- Database ACID properties
- Transaction management
- Error handling and logging
- Graceful degradation

### NFR-4 Usability
- Responsive design (mobile, tablet, desktop)
- Intuitive navigation
- Clear error messages
- Loading indicators
- Accessibility (WCAG 2.1 AA target)

### NFR-5 Maintainability
- Layered architecture
- Code documentation
- API documentation (OpenAPI)
- Unit and integration tests (>80% coverage)
- Consistent naming conventions
- Database migrations (Flyway)

### NFR-6 Scalability
- Stateless API (horizontal scaling)
- Database connection pooling
- Caching strategy (future)
- Async processing for heavy operations (future)

### NFR-7 Observability
- Structured logging
- Health check endpoints
- Metrics collection (future)
- Distributed tracing (AWS X-Ray, future)

## Out of Scope

The following are explicitly OUT OF SCOPE for this capstone project:

1. **Real Payment Integration:** Payment processing is simulated
2. **Email/SMS Notifications:** Notifications are simulated/logged
3. **Real Shipping Integration:** Delivery and tracking are simulated
4. **Advanced Recommendations:** ML-based recommendation engine (simple rule-based)
5. **Social Features:** Social login, sharing, etc.
6. **Multi-language Support:** English only
7. **Multi-currency Support:** Single currency (USD assumed)
8. **Inventory Management:** Stock levels simplified or unlimited
9. **Gift Cards:** Not implemented
10. **Loyalty Programs:** Not implemented
11. **Advanced Analytics:** Basic reporting only
12. **Mobile Apps:** Web application only
13. **Seller/Marketplace Features:** Single-vendor bookstore
14. **Book Previews/Reading:** Not implemented
15. **Subscription Model:** One-time purchases only

## Assumptions

1. **Data Seeding:** Initial catalog data (books, authors, publishers, categories) will be seeded via Flyway
2. **Payment Simulation:** All payment methods return simulated success/failure without real transactions
3. **Delivery Dates:** Calculated as order date + 3-7 days (simulated)
4. **Shipping Tracking:** Status progression simulated with timestamps
5. **Tax Calculation:** Simple percentage-based (e.g., 10% flat)
6. **Coupon Logic:** Basic validation (code match, expiry, min order, usage limit)
7. **Review Approval:** Reviews published immediately (no moderation workflow)
8. **Image Storage:** Book cover images referenced by URL (external or local path)
9. **Concurrency:** Optimistic locking for order and inventory updates
10. **User Verification:** Email/phone verification not enforced (account active immediately)
11. **Data Retention:** No data expiry or archival logic
12. **Geographic Scope:** Global shipping assumed (no region-specific restrictions)
13. **Search Engine:** Database full-text search (not Elasticsearch)
14. **Session Management:** JWT token-based (no server-side session store)
15. **API Versioning:** Single version (v1)

## Traceability to Customer Journeys

| IBM Journey Step | Requirement IDs |
|------------------|-----------------|
| 1. Login page | FR-1.2, FR-1.3 |
| 2. User authentication, order history, Buy Again, recommendations | FR-1.2, FR-7.1, FR-7.3, FR-9.1 |
| 3. Product catalogue | FR-2.1, FR-2.2 |
| 5. Select category | FR-2.1 |
| 6. Browse brands (publishers) | FR-2.6 |
| 7. Select product, delivery date, related products | FR-2.3, FR-10.1, FR-9.1 |
| 8. Add to basket | FR-4.1 |
| 9. Select delivery address | FR-5.1 |
| 10. Initiate payment, redeem gift points (coupons) | FR-6.1, FR-6.2, FR-5.3 |
| 11. Payment confirmation | FR-6.3 |
| 12. Purchase confirmation, cancel within 48 hours | FR-6.3, FR-7.4 |

## Approval Status

**Version:** 1.0  
**Status:** Draft - Pending Review  
**Author:** AWS Kiro  
**Date:** 2026-12-11
