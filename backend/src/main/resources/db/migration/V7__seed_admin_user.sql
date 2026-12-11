-- V7__seed_admin_user.sql
-- Password: Admin@123  (BCrypt hash)
INSERT INTO users (id, email, password_hash, first_name, last_name, role, is_active)
VALUES (
  gen_random_uuid(),
  'admin@bookworm.com',
  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj/SXoNDenPu',
  'Book Worm',
  'Admin',
  'ADMIN',
  true
);
