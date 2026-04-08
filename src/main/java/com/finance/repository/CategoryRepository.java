package com.finance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finance.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // ✅ Get all categories of a specific user
    List<Category> findByUserId(Long userId);

    // ✅ Find category by name + user (for validation)
    Optional<Category> findByNameAndUserId(String name, Long userId);

    // ✅ Check duplicate category for a user
    boolean existsByNameAndUserId(String name, Long userId);

    // ✅ Case-insensitive search
    Optional<Category> findByNameIgnoreCaseAndUserId(String name, Long userId);
}