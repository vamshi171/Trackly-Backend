# 📊 Trackly Sample Data Loader Guide

## Overview

The `DataLoader.java` class automatically populates your database with realistic sample data on application startup. This creates a fully functional demo environment for testing and showcasing your Trackly application.

---

## 🎯 What Gets Created

### Users (5 Total)

| Username | Email | Password | Role |
|----------|-------|----------|------|
| admin | admin@company.com | Admin@123 | ADMIN |
| john | john@gmail.com | User@123 | USER |
| priya | priya@gmail.com | User@123 | USER |
| alex | alex@gmail.com | User@123 | USER |
| sarah | sarah@gmail.com | User@123 | USER |

**Test Login:**
```
Admin: admin@company.com / Admin@123
Users: john@gmail.com / User@123 (or any user with User@123)
```

---

## 📂 Categories Created Per User

- Food
- Transport
- Rent
- Shopping
- Salary
- Entertainment
- Utilities

Each user gets their own set of categories linked to their profile.

---

## 💰 Expenses Overview

### Total Expenses Per User: ~40-50 expenses

#### Income Sources (Per User)
- **Monthly Salary**: $4,500 (income)
- Spread across 3 months (March, April, May 2026)

#### Fixed Monthly Expenses
- **Rent**: $1,200/month
- **Electricity Bill**: $120/month
- **Water & Internet**: $85/month

#### Variable Expenses
- **Groceries**: $65-100 per week (~4-5 transactions/month)
- **Restaurants**: $15-50 per transaction (~3-4 times/month)
- **Transport**: $20-60 per transaction (weekly)
- **Entertainment**: $10-50 per transaction
- **Shopping**: $30-200 per transaction

#### Admin User Additional
- **Project Income**: $5,000 (freelance project)
- **Freelance Payment**: $2,500
- **Office Rent**: $2,000
- **Equipment Purchase**: $1,500

---

## 🚀 How to Use

### Step 1: Ensure DataLoader is in Place
The file should be at:
```
src/main/java/com/finance/config/DataLoader.java
```

### Step 2: Start Your Backend
```bash
# From backend directory
mvn spring-boot:run
```

### Step 3: Check Console Output
You'll see:
```
✅ Admin user created: admin@company.com
✅ User created: john@gmail.com
✅ User created: priya@gmail.com
✅ User created: alex@gmail.com
✅ User created: sarah@gmail.com
✅ Categories created for all users
✅ Created 40+ expenses for john@gmail.com
✅ Created 40+ expenses for priya@gmail.com
✅ Created 40+ expenses for alex@gmail.com
✅ Created 40+ expenses for sarah@gmail.com
✅ Created 50+ expenses for admin@company.com

📊 SAMPLE DATA LOADED SUCCESSFULLY! 🎉

Test Credentials:
  Admin: admin@company.com / Admin@123
  User:  john@gmail.com / User@123
         priya@gmail.com / User@123
         alex@gmail.com / User@123
         sarah@gmail.com / User@123
```

### Step 4: Start Frontend
```bash
npm run dev
```

### Step 5: Login and View Data
1. Go to http://localhost:5173
2. Login with any user credentials
3. Dashboard will show:
   - ✅ Total Income
   - ✅ Total Expenses
   - ✅ Net Balance
   - ✅ This Month's Spending
   - ✅ Charts with real data
   - ✅ Top Categories
   - ✅ Recent Transactions

---

## 📊 Sample Dashboard After Loading

**For john@gmail.com:**
```
TOTAL INCOME:       $13,500 (3 months)
TOTAL EXPENSES:     $8,200 (groceries, food, utilities, etc.)
NET BALANCE:        +$5,300
THIS MONTH:         $4,500 (salary) - $2,700 (expenses)

Charts will show:
- Income vs Expenses trend
- Category breakdown (Food: $2,100, Transport: $1,200, etc.)
- Monthly spending pattern
```

**For admin@company.com:**
```
TOTAL INCOME:       $11,500
TOTAL EXPENSES:     $10,000+ (higher due to business expenses)
NET BALANCE:        +$1,500

Charts will show:
- Multiple income streams
- Business expense breakdown
- Detailed admin analytics
```

---

## 🔄 How DataLoader Works

1. **Startup Check**: When app starts, it checks if sample data exists
2. **Skip if Exists**: If data found, skips loading (prevents duplicates)
3. **Password Encoding**: All passwords are bcrypt encoded
4. **Date Distribution**: Expenses spread across 3 months (realistic)
5. **Randomization**: Some amounts randomized for realism
6. **User Isolation**: Each user only sees their own data

---

## 🎨 Features Demonstrated

### Dashboard
- ✅ Total income/expense calculations
- ✅ Monthly statistics
- ✅ Category breakdown charts
- ✅ Income vs Expense trend
- ✅ Recent transactions list

### Expenses Page
- ✅ Full expense list with pagination
- ✅ Filter by category
- ✅ Filter by date
- ✅ Search functionality
- ✅ Edit/Delete operations

### Reports Page
- ✅ Monthly analytics
- ✅ Category reports
- ✅ Income/Expense breakdown
- ✅ Trend analysis
- ✅ CSV export

### Admin Features
- ✅ Admin dashboard
- ✅ View all users
- ✅ View all expenses
- ✅ System-wide analytics
- ✅ User management

---

## 🗑️ Reset Data (If Needed)

If you want to reload data:

### Option 1: Delete Database
```bash
# Delete the MySQL database
DROP DATABASE finance_db;
CREATE DATABASE finance_db;

# Restart application
mvn spring-boot:run
```

### Option 2: Delete Specific Data
```sql
-- In MySQL
DELETE FROM expenses;
DELETE FROM categories;
DELETE FROM users;

-- Application will reload on next startup
```

---

## 🎯 Perfect For

- ✅ **Portfolio**: Shows fully functional application
- ✅ **Interviews**: Demonstrate real data handling
- ✅ **Testing**: Load test with realistic data
- ✅ **Demo**: Show to potential investors/employers
- ✅ **Development**: Debug with consistent data

---

## 📈 Data Statistics

### Distribution
- **Total Users**: 5 (1 admin + 4 regular)
- **Total Categories**: 35 (7 per user)
- **Total Expenses**: 200+ transactions
- **Date Range**: Last 3 months
- **Income/Expense Ratio**: Realistic (60% income, 40% expenses)

### Transaction Types
- **Income**: 15+ transactions (salary, freelance, projects)
- **Expenses**: 185+ transactions (daily, weekly, monthly)
- **Average Daily Transactions**: 2-3 per user

---

## ✨ Realistic Patterns

### John (Regular User)
- Consistent monthly salary
- Regular rent payment
- Weekly groceries
- 2-3 restaurant visits/month
- Weekly transport costs

### Priya (Regular User)
- Similar pattern to John
- Occasional high shopping expenses
- Regular entertainment spending
- Balanced income/expense

### Alex (Business-Focused)
- Multiple income streams
- Project-based income
- Office-related expenses
- Equipment purchases

### Sarah (Balanced Spender)
- Consistent patterns
- Moderate expenses
- Regular savings (high net balance)

### Admin (Analytics Demo)
- Multiple projects/income
- Business expenses
- High value transactions
- Used for admin dashboard showcase

---

## 🚨 Troubleshooting

### Data Not Appearing?
1. Check backend terminal for errors
2. Verify MySQL is running
3. Check credentials in `application.properties`
4. Check browser console for API errors

### Duplicate Data?
The loader checks for existing data. If you see duplicates:
1. Delete database
2. Restart backend
3. Reload frontend

### Wrong Amounts?
The data uses realistic randomization. Exact amounts vary each load.

### Can't Login?
Use exact credentials:
- **Email**: admin@company.com (or other emails)
- **Password**: Admin@123 (admin) or User@123 (users)

---

## 📝 Code Location

```
Backend
├── src/main/java/com/finance/config/
│   └── DataLoader.java  ← This file
├── src/main/java/com/finance/entity/
│   ├── User.java
│   ├── Category.java
│   ├── Expense.java
│   ├── ExpenseType.java
│   └── Role.java
└── src/main/java/com/finance/repository/
    ├── UserRepository.java
    ├── CategoryRepository.java
    └── ExpenseRepository.java
```

---

## 🎉 Result

### Before DataLoader
```
❌ Empty dashboard
❌ No charts
❌ No data to display
❌ Looks incomplete
```

### After DataLoader
```
✅ Full dashboard with real data
✅ Charts filled with analytics
✅ 200+ transactions visible
✅ Professional portfolio showcase
✅ Interview-ready application
```

---

## 🚀 Next Steps

1. **Start Backend**: `mvn spring-boot:run`
2. **Start Frontend**: `npm run dev`
3. **Login**: Use any credentials from table above
4. **Explore**: Navigate all pages to see populated data
5. **Screenshot**: Capture charts and dashboards for portfolio
6. **Share**: Show your GitHub repo with working data!

---

**✨ Your Trackly app is now ready for showcase! 🎊**

