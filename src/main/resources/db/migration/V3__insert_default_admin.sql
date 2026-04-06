-- ============================================================
-- V3 : Seed default admin user
-- BCrypt hash of "Admin@123"  (strength 10)
-- ============================================================

INSERT INTO users (full_name, email, password, role, active, created_at, updated_at)
SELECT
    'System Admin',
    'admin@zorvyn.io',
    '$2a$10$hxSgO6D8nTM4VXgdkctYDu8EltL14DZgO33Y3aIR7BkblbjZu1DJy',
    'ADMIN',
    1,
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@zorvyn.io'
);