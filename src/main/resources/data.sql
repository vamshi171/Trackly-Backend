-- ✅ Set default role for existing users without role
UPDATE users SET role = 'USER' WHERE role IS NULL;
