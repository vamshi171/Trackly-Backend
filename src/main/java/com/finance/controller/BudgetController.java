package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.BudgetDTO;
import com.finance.entity.Budget;
import com.finance.entity.Expense;
import com.finance.entity.User;
import com.finance.repository.BudgetRepository;
import com.finance.repository.ExpenseRepository;
import com.finance.repository.UserRepository;
import com.finance.service.BudgetService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    /**
     * POST /api/budgets - Set budget for current user and month
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BudgetDTO>> setBudget(
            @RequestBody Map<String, String> request) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        String monthYear = request.get("monthYear"); // Format: YYYY-MM
        BigDecimal amount = new BigDecimal(request.get("amount"));

        BudgetDTO budgetDTO = budgetService.setBudget(user.getId(), monthYear, amount);

        return ResponseEntity.ok(
            ApiResponse.<BudgetDTO>builder()
                .success(true)
                .message("Budget set successfully")
                .data(budgetDTO)
                .build()
        );
    }

    /**
     * GET /api/budgets/{monthYear} - Get budget for specific month
     */
    @GetMapping("/{monthYear}")
    public ResponseEntity<ApiResponse<BudgetDTO>> getBudget(@PathVariable String monthYear) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        BudgetDTO budgetDTO = budgetService.getBudget(user.getId(), monthYear);

        return ResponseEntity.ok(
            ApiResponse.<BudgetDTO>builder()
                .success(true)
                .message("Budget retrieved successfully")
                .data(budgetDTO)
                .build()
        );
    }

    /**
     * GET /api/budgets - Get all budgets for current user
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetDTO>>> getUserBudgets() {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        List<BudgetDTO> budgets = budgetService.getUserBudgets(user.getId());

        return ResponseEntity.ok(
            ApiResponse.<List<BudgetDTO>>builder()
                .success(true)
                .message("User budgets retrieved successfully")
                .data(budgets)
                .build()
        );
    }

    /**
     * GET /api/budgets/{monthYear}/status - Check budget status and spending
     */
    @GetMapping("/{monthYear}/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBudgetStatus(
            @PathVariable String monthYear) {
        
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Get budget
        Budget budget = budgetRepository.findByUserIdAndMonthYear(user.getId(), monthYear)
            .orElse(null);

        // Calculate total expenses for the month
        String[] parts = monthYear.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Expense> monthlyExpenses = expenseRepository.findAll().stream()
            .filter(e -> e.getUser().getId().equals(user.getId()))
            .filter(e -> {
                LocalDate expenseDate = e.getDate();
                return !expenseDate.isBefore(startDate) && !expenseDate.isAfter(endDate);
            })
            .toList();

        BigDecimal totalSpent = monthlyExpenses.stream()
            .map(Expense::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> status = new HashMap<>();
        status.put("monthYear", monthYear);
        status.put("budgetAmount", budget != null ? budget.getAmount() : null);
        status.put("totalSpent", totalSpent);
        
        if (budget != null) {
            BigDecimal remaining = budget.getAmount().subtract(totalSpent);
            boolean exceeded = remaining.compareTo(BigDecimal.ZERO) < 0;
            
            status.put("remaining", remaining);
            status.put("exceeded", exceeded);
            status.put("percentage", totalSpent.divide(budget.getAmount(), 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
        }

        return ResponseEntity.ok(
            ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Budget status retrieved successfully")
                .data(status)
                .build()
        );
    }

    /**
     * DELETE /api/budgets/{id} - Delete budget
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteBudget(@PathVariable Long id) {
        
        budgetRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Budget not found"));

        budgetService.deleteBudget(id);

        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("Budget deleted successfully")
                .data("Budget ID: " + id)
                .build()
        );
    }
}
