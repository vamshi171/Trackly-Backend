package com.finance.service;

import com.finance.dto.BudgetDTO;
import java.math.BigDecimal;
import java.util.List;

public interface BudgetService {

    // ✅ Set budget for a user and month
    BudgetDTO setBudget(Long userId, String monthYear, BigDecimal amount);

    // ✅ Get budget for specific month
    BudgetDTO getBudget(Long userId, String monthYear);

    // ✅ Get all budgets for user
    List<BudgetDTO> getUserBudgets(Long userId);

    // ✅ Check if user exceeded budget
    boolean isExceededBudget(Long userId, String monthYear, BigDecimal totalExpenses);

    // ✅ Delete budget
    void deleteBudget(Long budgetId);
}
