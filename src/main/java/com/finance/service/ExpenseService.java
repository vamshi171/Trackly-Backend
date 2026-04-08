package com.finance.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.finance.dto.ExpenseDTO;
import com.finance.dto.ExpenseRequestDTO;

public interface ExpenseService {

    // ✅ Create expense (user-based)
    ExpenseDTO addExpense(Long userId, ExpenseRequestDTO dto);

    // ✅ Get expense (validate ownership)
    ExpenseDTO getExpenseById(Long userId, Long expenseId);

    // ✅ Update expense
    ExpenseDTO updateExpense(Long userId, Long expenseId, ExpenseRequestDTO dto);

    // ✅ Delete expense
    void deleteExpense(Long userId, Long expenseId);

    // ✅ Advanced filtering with pagination
    Page<ExpenseDTO> getExpenses(
            Long userId,
            Long categoryId,
            LocalDate date,
            Pageable pageable
    );
}