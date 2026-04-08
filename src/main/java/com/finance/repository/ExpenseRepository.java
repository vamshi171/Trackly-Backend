package com.finance.repository;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.finance.entity.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // ✅ Get all expenses by user
    Page<Expense> findByUserId(Long userId, Pageable pageable);

    // ✅ Filter by user + category
    Page<Expense> findByUserIdAndCategoryId(Long userId, Long categoryId, Pageable pageable);

    // ✅ Filter by user + date
    Page<Expense> findByUserIdAndDate(Long userId, LocalDate date, Pageable pageable);

    // ✅ Filter by user + category + date
    Page<Expense> findByUserIdAndCategoryIdAndDate(
            Long userId,
            Long categoryId,
            LocalDate date,
            Pageable pageable
    );

    // ✅ Advanced filtering (INTERVIEW LEVEL)
    @Query("""
        SELECT e FROM Expense e
        WHERE e.user.id = :userId
        AND (:categoryId IS NULL OR e.category.id = :categoryId)
        AND (:date IS NULL OR e.date = :date)
    """)
    Page<Expense> findWithFilters(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("date") LocalDate date,
            Pageable pageable
    );
}