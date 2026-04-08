package com.finance.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.finance.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // ✅ Find user by username
    Optional<User> findByUsername(String username);

    // ✅ Check if username already exists (for registration)
    boolean existsByUsername(String username);

    // ✅ Case-insensitive search
    Optional<User> findByUsernameIgnoreCase(String username);

    // ✅ Fetch user with expenses (JOIN FETCH)
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.expenses WHERE u.username = :username")
    Optional<User> findUserWithExpenses(String username);

    // ✅ Fetch user with categories
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.categories WHERE u.username = :username")
    Optional<User> findUserWithCategories(String username);
}