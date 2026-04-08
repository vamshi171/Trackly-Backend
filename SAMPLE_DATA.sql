-- ================================================
-- TRACKLY SAMPLE DATA - SQL INSERT SCRIPT
-- ================================================
-- This script provides alternative SQL inserts
-- Use if DataLoader doesn't work or for quick testing
-- 
-- Note: Passwords shown are hashed bcrypt values
-- Plain passwords: Admin@123, User@123
-- ================================================

-- ================================================
-- 1. USERS
-- ================================================

INSERT INTO users (username, email, password, role, created_at, updated_at) VALUES
('admin', 'admin@company.com', '$2a$10$abcdefghijklmnopqrstuvwxyz1234567890', 'ADMIN', NOW(), NOW()),
('john', 'john@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz1234567890', 'USER', NOW(), NOW()),
('priya', 'priya@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz1234567890', 'USER', NOW(), NOW()),
('alex', 'alex@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz1234567890', 'USER', NOW(), NOW()),
('sarah', 'sarah@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz1234567890', 'USER', NOW(), NOW());

-- Get user IDs (you'll need to get these from the database)
-- SELECT id FROM users;
-- Replace @admin_id, @john_id, etc. with actual IDs

-- ================================================
-- 2. CATEGORIES (7 per user)
-- ================================================

-- Categories for Admin (ID = 1, update accordingly)
INSERT INTO categories (name, user_id, created_at, updated_at) VALUES
('Food', 1, NOW(), NOW()),
('Transport', 1, NOW(), NOW()),
('Rent', 1, NOW(), NOW()),
('Shopping', 1, NOW(), NOW()),
('Salary', 1, NOW(), NOW()),
('Entertainment', 1, NOW(), NOW()),
('Utilities', 1, NOW(), NOW());

-- Categories for John (ID = 2)
INSERT INTO categories (name, user_id, created_at, updated_at) VALUES
('Food', 2, NOW(), NOW()),
('Transport', 2, NOW(), NOW()),
('Rent', 2, NOW(), NOW()),
('Shopping', 2, NOW(), NOW()),
('Salary', 2, NOW(), NOW()),
('Entertainment', 2, NOW(), NOW()),
('Utilities', 2, NOW(), NOW());

-- Categories for Priya (ID = 3)
INSERT INTO categories (name, user_id, created_at, updated_at) VALUES
('Food', 3, NOW(), NOW()),
('Transport', 3, NOW(), NOW()),
('Rent', 3, NOW(), NOW()),
('Shopping', 3, NOW(), NOW()),
('Salary', 3, NOW(), NOW()),
('Entertainment', 3, NOW(), NOW()),
('Utilities', 3, NOW(), NOW());

-- Categories for Alex (ID = 4)
INSERT INTO categories (name, user_id, created_at, updated_at) VALUES
('Food', 4, NOW(), NOW()),
('Transport', 4, NOW(), NOW()),
('Rent', 4, NOW(), NOW()),
('Shopping', 4, NOW(), NOW()),
('Salary', 4, NOW(), NOW()),
('Entertainment', 4, NOW(), NOW()),
('Utilities', 4, NOW(), NOW());

-- Categories for Sarah (ID = 5)
INSERT INTO categories (name, user_id, created_at, updated_at) VALUES
('Food', 5, NOW(), NOW()),
('Transport', 5, NOW(), NOW()),
('Rent', 5, NOW(), NOW()),
('Shopping', 5, NOW(), NOW()),
('Salary', 5, NOW(), NOW()),
('Entertainment', 5, NOW(), NOW()),
('Utilities', 5, NOW(), NOW());

-- ================================================
-- 3. EXPENSES - JOHN's EXPENSES (User ID = 2)
-- ================================================

-- Monthly Income
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('Monthly Salary', 4500.00, 'INCOME', 10, 2, '2026-05-01', 'Regular monthly income', NOW(), NOW()),
('Monthly Salary', 4500.00, 'INCOME', 10, 2, '2026-04-01', 'Regular monthly income', NOW(), NOW()),
('Monthly Salary', 4500.00, 'INCOME', 10, 2, '2026-03-01', 'Regular monthly income', NOW(), NOW());

-- Rent (5th of month)
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('House Rent Payment', 1200.00, 'EXPENSE', 12, 2, '2026-05-05', 'Monthly rent for apartment', NOW(), NOW()),
('House Rent Payment', 1200.00, 'EXPENSE', 12, 2, '2026-04-05', 'Monthly rent for apartment', NOW(), NOW()),
('House Rent Payment', 1200.00, 'EXPENSE', 12, 2, '2026-03-05', 'Monthly rent for apartment', NOW(), NOW());

-- Utilities
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('Electricity Bill', 120.50, 'EXPENSE', 14, 2, '2026-05-20', 'Monthly electricity bill', NOW(), NOW()),
('Water & Internet', 85.00, 'EXPENSE', 14, 2, '2026-05-22', 'Water and internet combined', NOW(), NOW()),
('Electricity Bill', 120.50, 'EXPENSE', 14, 2, '2026-04-20', 'Monthly electricity bill', NOW(), NOW()),
('Water & Internet', 85.00, 'EXPENSE', 14, 2, '2026-04-22', 'Water and internet combined', NOW(), NOW()),
('Electricity Bill', 120.50, 'EXPENSE', 14, 2, '2026-03-20', 'Monthly electricity bill', NOW(), NOW()),
('Water & Internet', 85.00, 'EXPENSE', 14, 2, '2026-03-22', 'Water and internet combined', NOW(), NOW());

-- Groceries (Weekly - 4 per month × 3 months = 12)
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('Grocery Shopping at Walmart', 75.50, 'EXPENSE', 8, 2, '2026-05-21', 'Weekly groceries', NOW(), NOW()),
('Fresh Vegetables from Market', 68.00, 'EXPENSE', 8, 2, '2026-05-14', 'Weekly groceries', NOW(), NOW()),
('Weekly Grocery Run', 82.30, 'EXPENSE', 8, 2, '2026-05-07', 'Weekly groceries', NOW(), NOW()),
('Costco Grocery Shopping', 95.00, 'EXPENSE', 8, 2, '2026-04-30', 'Weekly groceries', NOW(), NOW()),
('Grocery Shopping at Walmart', 72.50, 'EXPENSE', 8, 2, '2026-04-23', 'Weekly groceries', NOW(), NOW()),
('Fresh Vegetables from Market', 71.00, 'EXPENSE', 8, 2, '2026-04-16', 'Weekly groceries', NOW(), NOW()),
('Weekly Grocery Run', 85.30, 'EXPENSE', 8, 2, '2026-04-09', 'Weekly groceries', NOW(), NOW()),
('Costco Grocery Shopping', 92.00, 'EXPENSE', 8, 2, '2026-04-02', 'Weekly groceries', NOW(), NOW()),
('Grocery Shopping at Walmart', 78.50, 'EXPENSE', 8, 2, '2026-03-26', 'Weekly groceries', NOW(), NOW()),
('Fresh Vegetables from Market', 69.00, 'EXPENSE', 8, 2, '2026-03-19', 'Weekly groceries', NOW(), NOW()),
('Weekly Grocery Run', 83.30, 'EXPENSE', 8, 2, '2026-03-12', 'Weekly groceries', NOW(), NOW()),
('Costco Grocery Shopping', 94.00, 'EXPENSE', 8, 2, '2026-03-05', 'Weekly groceries', NOW(), NOW());

-- Restaurants (3 per month)
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('Lunch at McDonald\'s', 12.50, 'EXPENSE', 8, 2, '2026-05-19', 'Dining out', NOW(), NOW()),
('Dinner at Pizza Hut', 35.00, 'EXPENSE', 8, 2, '2026-05-12', 'Dining out', NOW(), NOW()),
('Coffee at Starbucks', 6.50, 'EXPENSE', 8, 2, '2026-05-05', 'Dining out', NOW(), NOW()),
('Lunch at McDonald\'s', 13.00, 'EXPENSE', 8, 2, '2026-04-18', 'Dining out', NOW(), NOW()),
('Dinner at Pizza Hut', 36.00, 'EXPENSE', 8, 2, '2026-04-11', 'Dining out', NOW(), NOW()),
('Coffee at Starbucks', 6.00, 'EXPENSE', 8, 2, '2026-04-04', 'Dining out', NOW(), NOW()),
('Lunch at McDonald\'s', 12.75, 'EXPENSE', 8, 2, '2026-03-17', 'Dining out', NOW(), NOW()),
('Dinner at Pizza Hut', 34.50, 'EXPENSE', 8, 2, '2026-03-10', 'Dining out', NOW(), NOW()),
('Coffee at Starbucks', 6.25, 'EXPENSE', 8, 2, '2026-03-03', 'Dining out', NOW(), NOW());

-- Transport (Weekly)
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('Uber Ride to Office', 25.00, 'EXPENSE', 9, 2, '2026-05-20', 'Transportation expense', NOW(), NOW()),
('Gas Refill', 50.00, 'EXPENSE', 9, 2, '2026-05-13', 'Transportation expense', NOW(), NOW()),
('Taxi to Airport', 45.00, 'EXPENSE', 9, 2, '2026-05-06', 'Transportation expense', NOW(), NOW()),
('Metro/Bus Card Recharge', 35.00, 'EXPENSE', 9, 2, '2026-04-29', 'Transportation expense', NOW(), NOW()),
('Uber Ride to Office', 28.00, 'EXPENSE', 9, 2, '2026-04-22', 'Transportation expense', NOW(), NOW()),
('Gas Refill', 52.00, 'EXPENSE', 9, 2, '2026-04-15', 'Transportation expense', NOW(), NOW()),
('Taxi to Airport', 42.00, 'EXPENSE', 9, 2, '2026-04-08', 'Transportation expense', NOW(), NOW()),
('Metro/Bus Card Recharge', 38.00, 'EXPENSE', 9, 2, '2026-04-01', 'Transportation expense', NOW(), NOW()),
('Uber Ride to Office', 26.00, 'EXPENSE', 9, 2, '2026-03-25', 'Transportation expense', NOW(), NOW()),
('Gas Refill', 51.00, 'EXPENSE', 9, 2, '2026-03-18', 'Transportation expense', NOW(), NOW()),
('Taxi to Airport', 44.00, 'EXPENSE', 9, 2, '2026-03-11', 'Transportation expense', NOW(), NOW()),
('Metro/Bus Card Recharge', 36.00, 'EXPENSE', 9, 2, '2026-03-04', 'Transportation expense', NOW(), NOW());

-- Entertainment
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('Netflix Subscription', 15.99, 'EXPENSE', 13, 2, '2026-05-18', 'Entertainment expense', NOW(), NOW()),
('Movie Tickets', 35.00, 'EXPENSE', 13, 2, '2026-05-10', 'Entertainment expense', NOW(), NOW()),
('Concert Tickets', 75.00, 'EXPENSE', 13, 2, '2026-04-28', 'Entertainment expense', NOW(), NOW()),
('Gaming Subscription Pass', 9.99, 'EXPENSE', 13, 2, '2026-04-20', 'Entertainment expense', NOW(), NOW()),
('Book Purchase', 18.50, 'EXPENSE', 13, 2, '2026-04-12', 'Entertainment expense', NOW(), NOW()),
('Netflix Subscription', 15.99, 'EXPENSE', 13, 2, '2026-03-15', 'Entertainment expense', NOW(), NOW()),
('Movie Tickets', 32.00, 'EXPENSE', 13, 2, '2026-03-08', 'Entertainment expense', NOW(), NOW()),
('Concert Tickets', 70.00, 'EXPENSE', 13, 2, '2026-03-01', 'Entertainment expense', NOW(), NOW()),
('Gaming Subscription Pass', 9.99, 'EXPENSE', 13, 2, '2026-02-15', 'Entertainment expense', NOW(), NOW());

-- Shopping
INSERT INTO expenses (title, amount, type, category_id, user_id, date, note, created_at, updated_at) VALUES
('Amazon Purchase - Electronics', 125.00, 'EXPENSE', 11, 2, '2026-05-17', 'Shopping expense', NOW(), NOW()),
('Clothing Store Purchase', 89.50, 'EXPENSE', 11, 2, '2026-05-09', 'Shopping expense', NOW(), NOW()),
('Shoe Shopping', 65.00, 'EXPENSE', 11, 2, '2026-04-25', 'Shopping expense', NOW(), NOW()),
('Home Decor Items', 150.00, 'EXPENSE', 11, 2, '2026-04-17', 'Shopping expense', NOW(), NOW()),
('Personal Care Products', 45.00, 'EXPENSE', 11, 2, '2026-04-09', 'Shopping expense', NOW(), NOW()),
('Amazon Purchase - Electronics', 99.99, 'EXPENSE', 11, 2, '2026-03-20', 'Shopping expense', NOW(), NOW());

-- ================================================
-- NOTES FOR IMPLEMENTATION
-- ================================================
/*

HOW TO USE THIS SCRIPT:

1. LOGIN TO MYSQL:
   mysql -u root -p finance_db

2. GET USER IDs:
   SELECT id FROM users;
   
   Record the IDs:
   - Admin: 1
   - John: 2
   - Priya: 3
   - Alex: 4
   - Sarah: 5

3. GET CATEGORY IDs:
   SELECT id, name, user_id FROM categories;
   
   You'll need these for the INSERT statements:
   - User 1 categories: 1-7
   - User 2 categories: 8-14
   - User 3 categories: 15-21
   - User 4 categories: 22-28
   - User 5 categories: 29-35

4. RUN THIS SCRIPT:
   source path/to/this/file.sql

5. VERIFY DATA:
   SELECT COUNT(*) FROM users;
   SELECT COUNT(*) FROM categories;
   SELECT COUNT(*) FROM expenses;

IMPORTANT NOTES:

- Passwords shown are examples - use actual bcrypt hashes
- To generate bcrypt hash for password "User@123":
  Use an online bcrypt tool or Spring Security encoder
  
- Dates are hardcoded - update them to match current month
  Replace 2026-05, 2026-04, 2026-03 with actual dates
  
- Category IDs need to be updated based on your actual IDs
  
- Replace amount values to match your data range

*/
