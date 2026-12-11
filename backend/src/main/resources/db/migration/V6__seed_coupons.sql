-- V6__seed_coupons.sql
INSERT INTO coupons (id, code, description, discount_type, discount_value, min_order_value, max_usage_count, expires_at, is_active)
VALUES
  (gen_random_uuid(), 'WELCOME10',  'Welcome discount – 10% off your first order',    'PERCENTAGE',   10.00, 0.00,    1000, NOW() + INTERVAL '1 year', true),
  (gen_random_uuid(), 'SAVE5',      'Save $5 on orders over $25',                      'FIXED_AMOUNT',  5.00, 25.00,   500, NOW() + INTERVAL '6 months', true),
  (gen_random_uuid(), 'BOOKWORM20', 'Book Worm loyalty – 20% off orders over $50',     'PERCENTAGE',   20.00, 50.00,   NULL, NULL, true);
