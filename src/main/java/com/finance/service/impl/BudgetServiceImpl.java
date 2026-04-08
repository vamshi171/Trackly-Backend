package com.finance.service.impl;

import com.finance.dto.BudgetDTO;
import com.finance.entity.Budget;
import com.finance.entity.User;
import com.finance.repository.BudgetRepository;
import com.finance.repository.UserRepository;
import com.finance.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    @Override
    public BudgetDTO setBudget(Long userId, String monthYear, BigDecimal amount) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        Budget budget = budgetRepository.findByUserIdAndMonthYear(userId, monthYear)
            .orElseGet(() -> Budget.builder()
                .user(user)
                .monthYear(monthYear)
                .build()
            );

        budget.setAmount(amount);
        Budget savedBudget = budgetRepository.save(budget);
        
        return convertToBudgetDTO(savedBudget);
    }

    @Override
    public BudgetDTO getBudget(Long userId, String monthYear) {
        Budget budget = budgetRepository.findByUserIdAndMonthYear(userId, monthYear)
            .orElseThrow(() -> new RuntimeException("Budget not found"));

        return convertToBudgetDTO(budget);
    }

    @Override
    public List<BudgetDTO> getUserBudgets(Long userId) {
        List<Budget> budgets = budgetRepository.findByUserId(userId);
        return budgets.stream()
            .map(this::convertToBudgetDTO)
            .collect(Collectors.toList());
    }

    @Override
    public boolean isExceededBudget(Long userId, String monthYear, BigDecimal totalExpenses) {
        return budgetRepository.findByUserIdAndMonthYear(userId, monthYear)
            .map(budget -> totalExpenses.compareTo(budget.getAmount()) > 0)
            .orElse(false);
    }

    @Override
    public void deleteBudget(Long budgetId) {
        budgetRepository.deleteById(budgetId);
    }

    // ✅ Helper method
    private BudgetDTO convertToBudgetDTO(Budget budget) {
        return BudgetDTO.builder()
            .id(budget.getId())
            .userId(budget.getUser().getId())
            .monthYear(budget.getMonthYear())
            .amount(budget.getAmount())
            .createdAt(budget.getCreatedAt())
            .updatedAt(budget.getUpdatedAt())
            .build();
    }
}
