package com.finance.config;

import com.finance.entity.*;
import com.finance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.*;

/**
 * DataLoader - Sample Data Generator for Trackly Application
 * 
 * Creates realistic sample data including:
 * - 1 Admin user + 4 Regular users
 * - Categories (Food, Transport, Rent, Shopping, Salary, Entertainment, Utilities)
 * - 30+ realistic expenses per user across 3 months
 * - Mix of INCOME and EXPENSE types
 * 
 * Run once on application startup to populate database
 */
@Configuration
@RequiredArgsConstructor
public class DataLoader {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner loadData(
            UserRepository userRepo,
            CategoryRepository categoryRepo,
            ExpenseRepository expenseRepo
    ) {
        return args -> {
            // Check if data already exists
            if (userRepo.findByUsername("admin").isPresent()) {
                System.out.println("✅ Sample data already exists. Skipping initialization.");
                return;
            }

            System.out.println("📊 Loading sample data for Trackly...");

            // ==================== CREATE USERS ====================
            User admin = userRepo.save(User.builder()
                    .username("admin")
                    .email("admin@company.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .build());
            System.out.println("✅ Admin user created: admin@company.com");

            User john = userRepo.save(User.builder()
                    .username("john")
                    .email("john@gmail.com")
                    .password(passwordEncoder.encode("User@123"))
                    .role(Role.USER)
                    .build());
            System.out.println("✅ User created: john@gmail.com");

            User priya = userRepo.save(User.builder()
                    .username("priya")
                    .email("priya@gmail.com")
                    .password(passwordEncoder.encode("User@123"))
                    .role(Role.USER)
                    .build());
            System.out.println("✅ User created: priya@gmail.com");

            User alex = userRepo.save(User.builder()
                    .username("alex")
                    .email("alex@gmail.com")
                    .password(passwordEncoder.encode("User@123"))
                    .role(Role.USER)
                    .build());
            System.out.println("✅ User created: alex@gmail.com");

            User sarah = userRepo.save(User.builder()
                    .username("sarah")
                    .email("sarah@gmail.com")
                    .password(passwordEncoder.encode("User@123"))
                    .role(Role.USER)
                    .build());
            System.out.println("✅ User created: sarah@gmail.com");

            // ==================== CREATE CATEGORIES ====================
            String[] categoryNames = {"Food", "Transport", "Rent", "Shopping", "Salary", "Entertainment", "Utilities"};
            Map<String, Category> adminCategories = new HashMap<>();
            Map<String, Category> johnCategories = new HashMap<>();
            Map<String, Category> priyaCategories = new HashMap<>();
            Map<String, Category> alexCategories = new HashMap<>();
            Map<String, Category> sarahCategories = new HashMap<>();

            // Categories for Admin
            for (String name : categoryNames) {
                adminCategories.put(name, categoryRepo.save(Category.builder()
                        .name(name)
                        .user(admin)
                        .build()));
            }

            // Categories for John
            for (String name : categoryNames) {
                johnCategories.put(name, categoryRepo.save(Category.builder()
                        .name(name)
                        .user(john)
                        .build()));
            }

            // Categories for Priya
            for (String name : categoryNames) {
                priyaCategories.put(name, categoryRepo.save(Category.builder()
                        .name(name)
                        .user(priya)
                        .build()));
            }

            // Categories for Alex
            for (String name : categoryNames) {
                alexCategories.put(name, categoryRepo.save(Category.builder()
                        .name(name)
                        .user(alex)
                        .build()));
            }

            // Categories for Sarah
            for (String name : categoryNames) {
                sarahCategories.put(name, categoryRepo.save(Category.builder()
                        .name(name)
                        .user(sarah)
                        .build()));
            }
            System.out.println("✅ Categories created for all users");

            // ==================== CREATE EXPENSES ====================
            LocalDate today = LocalDate.now();

            // ADMIN EXPENSES (Mixed data for analytics)
            createAdminExpenses(admin, adminCategories, expenseRepo, today);

            // JOHN'S EXPENSES (Regular user - consistent income/expenses)
            createUserExpenses(john, johnCategories, expenseRepo, today, "john");

            // PRIYA'S EXPENSES (Regular user - different pattern)
            createUserExpenses(priya, priyaCategories, expenseRepo, today, "priya");

            // ALEX'S EXPENSES (Regular user - business focused)
            createUserExpenses(alex, alexCategories, expenseRepo, today, "alex");

            // SARAH'S EXPENSES (Regular user - balanced)
            createUserExpenses(sarah, sarahCategories, expenseRepo, today, "sarah");

            System.out.println("✅ All expenses created successfully!");
            System.out.println("\n📊 SAMPLE DATA LOADED SUCCESSFULLY! 🎉");
            System.out.println("\nTest Credentials:");
            System.out.println("  Admin: admin@company.com / Admin@123");
            System.out.println("  User:  john@gmail.com / User@123");
            System.out.println("         priya@gmail.com / User@123");
            System.out.println("         alex@gmail.com / User@123");
            System.out.println("         sarah@gmail.com / User@123");
        };
    }

    /**
     * Create expenses for regular users
     */
    private void createUserExpenses(User user, Map<String, Category> categories, 
                                   ExpenseRepository expenseRepo, LocalDate today, String userName) {
        int count = 0;

        // Monthly Salary (INCOME) - 1st of month
        for (int month = 0; month < 3; month++) {
            expenseRepo.save(Expense.builder()
                    .title("Monthly Salary")
                    .amount(4500.00)
                    .type(ExpenseType.INCOME)
                    .category(categories.get("Salary"))
                    .date(today.minusMonths(month).withDayOfMonth(1))
                    .note("Regular monthly income")
                    .user(user)
                    .build());
            count++;
        }

        // Rent (Fixed expense - 5th of month)
        for (int month = 0; month < 3; month++) {
            expenseRepo.save(Expense.builder()
                    .title("House Rent Payment")
                    .amount(1200.00)
                    .type(ExpenseType.EXPENSE)
                    .category(categories.get("Rent"))
                    .date(today.minusMonths(month).withDayOfMonth(5))
                    .note("Monthly rent for apartment")
                    .user(user)
                    .build());
            count++;
        }

        // Utilities (Monthly)
        for (int month = 0; month < 3; month++) {
            expenseRepo.save(Expense.builder()
                    .title("Electricity Bill")
                    .amount(120.50)
                    .type(ExpenseType.EXPENSE)
                    .category(categories.get("Utilities"))
                    .date(today.minusMonths(month).withDayOfMonth(20))
                    .note("Monthly electricity bill")
                    .user(user)
                    .build());
            count++;

            expenseRepo.save(Expense.builder()
                    .title("Water & Internet")
                    .amount(85.00)
                    .type(ExpenseType.EXPENSE)
                    .category(categories.get("Utilities"))
                    .date(today.minusMonths(month).withDayOfMonth(22))
                    .note("Water and internet combined")
                    .user(user)
                    .build());
            count++;
        }

        // Groceries (Weekly - ~4 times per month)
        String[] groceryTitles = {"Grocery Shopping at Walmart", "Fresh Vegetables from Market", 
                                  "Weekly Grocery Run", "Costco Grocery Shopping"};
        for (int month = 0; month < 3; month++) {
            for (int week = 0; week < 4; week++) {
                expenseRepo.save(Expense.builder()
                        .title(groceryTitles[week % groceryTitles.length])
                        .amount(65.00 + (Math.random() * 35)) // 65-100
                        .type(ExpenseType.EXPENSE)
                        .category(categories.get("Food"))
                        .date(today.minusMonths(month).minusWeeks(week))
                        .note("Weekly groceries")
                        .user(user)
                        .build());
                count++;
            }
        }

        // Restaurant visits (2-3 times per month)
        String[] restaurants = {"Lunch at McDonald's", "Dinner at Pizza Hut", "Coffee at Starbucks",
                               "Brunch at Local Cafe", "Dinner at Olive Garden"};
        for (int month = 0; month < 3; month++) {
            for (int i = 0; i < 3; i++) {
                expenseRepo.save(Expense.builder()
                        .title(restaurants[(int)(Math.random() * restaurants.length)])
                        .amount(15.00 + (Math.random() * 35)) // 15-50
                        .type(ExpenseType.EXPENSE)
                        .category(categories.get("Food"))
                        .date(today.minusMonths(month).minusDays((int)(Math.random() * 28)))
                        .note("Dining out")
                        .user(user)
                        .build());
                count++;
            }
        }

        // Transport (Uber, Gas, etc - weekly)
        String[] transportTitles = {"Uber Ride to Office", "Gas Refill", "Taxi to Airport", 
                                   "Metro/Bus Card Recharge", "Car Maintenance"};
        for (int month = 0; month < 3; month++) {
            for (int week = 0; week < 4; week++) {
                expenseRepo.save(Expense.builder()
                        .title(transportTitles[week % transportTitles.length])
                        .amount(20.00 + (Math.random() * 40)) // 20-60
                        .type(ExpenseType.EXPENSE)
                        .category(categories.get("Transport"))
                        .date(today.minusMonths(month).minusWeeks(week))
                        .note("Transportation expense")
                        .user(user)
                        .build());
                count++;
            }
        }

        // Entertainment (Movies, subscriptions, etc)
        String[] entertainmentTitles = {"Netflix Subscription", "Movie Tickets", "Concert Tickets",
                                       "Gaming Subscription Pass", "Book Purchase"};
        for (int i = 0; i < 9; i++) {
            expenseRepo.save(Expense.builder()
                    .title(entertainmentTitles[i % entertainmentTitles.length])
                    .amount(10.00 + (Math.random() * 40)) // 10-50
                    .type(ExpenseType.EXPENSE)
                    .category(categories.get("Entertainment"))
                    .date(today.minusDays((int)(Math.random() * 85)))
                    .note("Entertainment expense")
                    .user(user)
                    .build());
            count++;
        }

        // Shopping (Clothes, accessories, etc)
        String[] shoppingTitles = {"Amazon Purchase - Electronics", "Clothing Store Purchase",
                                  "Shoe Shopping", "Home Decor Items", "Personal Care Products"};
        for (int i = 0; i < 6; i++) {
            expenseRepo.save(Expense.builder()
                    .title(shoppingTitles[i % shoppingTitles.length])
                    .amount(30.00 + (Math.random() * 170)) // 30-200
                    .type(ExpenseType.EXPENSE)
                    .category(categories.get("Shopping"))
                    .date(today.minusDays((int)(Math.random() * 85)))
                    .note("Shopping expense")
                    .user(user)
                    .build());
            count++;
        }

        System.out.println("✅ Created " + count + " expenses for " + userName + "@gmail.com");
    }

    /**
     * Create diverse expenses for admin user to test analytics
     */
    private void createAdminExpenses(User admin, Map<String, Category> categories, 
                                    ExpenseRepository expenseRepo, LocalDate today) {
        int count = 0;

        // Multiple income sources
        expenseRepo.save(Expense.builder()
                .title("Software Development Project Income")
                .amount(5000.00)
                .type(ExpenseType.INCOME)
                .category(categories.get("Salary"))
                .date(today.minusMonths(1).withDayOfMonth(1))
                .note("Project completion payment")
                .user(admin)
                .build());
        count++;

        expenseRepo.save(Expense.builder()
                .title("Monthly Salary")
                .amount(4000.00)
                .type(ExpenseType.INCOME)
                .category(categories.get("Salary"))
                .date(today.withDayOfMonth(1))
                .note("Regular salary")
                .user(admin)
                .build());
        count++;

        expenseRepo.save(Expense.builder()
                .title("Freelance Project Payment")
                .amount(2500.00)
                .type(ExpenseType.INCOME)
                .category(categories.get("Salary"))
                .date(today.minusDays(15))
                .note("Freelance work")
                .user(admin)
                .build());
        count++;

        // High value expenses
        expenseRepo.save(Expense.builder()
                .title("Office Rent Payment")
                .amount(2000.00)
                .type(ExpenseType.EXPENSE)
                .category(categories.get("Rent"))
                .date(today.withDayOfMonth(5))
                .note("Monthly office rent")
                .user(admin)
                .build());
        count++;

        expenseRepo.save(Expense.builder()
                .title("Company Equipment Purchase")
                .amount(1500.00)
                .type(ExpenseType.EXPENSE)
                .category(categories.get("Shopping"))
                .date(today.minusDays(20))
                .note("Laptops and monitors")
                .user(admin)
                .build());
        count++;

        // Regular expenses
        for (int i = 0; i < 15; i++) {
            String[] titles = {"Team Lunch Meeting", "Office Supplies", "Software License",
                             "Internet Bill", "Electricity Bill", "Grocery Shopping",
                             "Uber to Meeting", "Coffee with Client", "Printer Maintenance",
                             "Marketing Expense", "Client Dinner", "Conference Ticket",
                             "Training Course", "Book Purchase", "Stationary Supplies"};
            
            String[] categoryKeys = {"Food", "Shopping", "Entertainment", "Utilities", 
                                    "Transport", "Entertainment", "Transport", "Food",
                                    "Shopping", "Entertainment", "Food", "Entertainment",
                                    "Entertainment", "Entertainment", "Shopping"};
            
            expenseRepo.save(Expense.builder()
                    .title(titles[i])
                    .amount(20.00 + (Math.random() * 200))
                    .type(ExpenseType.EXPENSE)
                    .category(categories.get(categoryKeys[i]))
                    .date(today.minusDays((int)(Math.random() * 85)))
                    .note("Admin expense")
                    .user(admin)
                    .build());
            count++;
        }

        System.out.println("✅ Created " + count + " expenses for admin@company.com");
    }
}
