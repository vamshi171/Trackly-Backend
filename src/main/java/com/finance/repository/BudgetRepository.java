package com.finance.repository;

import com.finance.entity.Budget;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    // ✅ Find budget for specific user and month
    Optional<Budget> findByUserIdAndMonthYear(Long userId, String monthYear);

    // ✅ Find all budgets for a user
    List<Budget> findByUserId(Long userId);

    // ✅ Check if budget exists for month
    boolean existsByUserIdAndMonthYear(Long userId, String monthYear);
}
