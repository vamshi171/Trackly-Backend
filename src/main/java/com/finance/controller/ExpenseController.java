package com.finance.controller;

import com.finance.dto.*;
import com.finance.service.ExpenseService;
import com.finance.service.UserService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ExpenseController {

        private final ExpenseService expenseService;
        private final UserService userService;

    // ✅ CREATE
    @PostMapping
    public ApiResponse<ExpenseDTO> addExpense(
            @Valid @RequestBody ExpenseRequestDTO requestDTO
    ) {

        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();

        ExpenseDTO dto = expenseService.addExpense(userId, requestDTO);

        return ApiResponse.<ExpenseDTO>builder()
                .success(true)
                .message("Expense created successfully")
                .data(dto)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // ✅ GET BY ID
    @GetMapping("/{id}")
    public ApiResponse<ExpenseDTO> getExpense(
            @PathVariable Long id
    ) {

        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();

        ExpenseDTO dto = expenseService.getExpenseById(userId, id);

        return ApiResponse.<ExpenseDTO>builder()
                .success(true)
                .message("Expense fetched successfully")
                .data(dto)
                .build();
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    public ApiResponse<ExpenseDTO> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequestDTO requestDTO
    ) {

        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();

        ExpenseDTO dto = expenseService.updateExpense(userId, id, requestDTO);

        return ApiResponse.<ExpenseDTO>builder()
                .success(true)
                .message("Expense updated successfully")
                .data(dto)
                .build();
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteExpense(
            @PathVariable Long id
    ) {

        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();

        expenseService.deleteExpense(userId, id);

        return ApiResponse.<String>builder()
                .success(true)
                .message("Expense deleted successfully")
                .data(null)
                .build();
    }

    // ✅ FILTER + PAGINATION
    @GetMapping
    public ApiResponse<Page<ExpenseDTO>> getExpenses(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);

        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();

        Page<ExpenseDTO> data =
                expenseService.getExpenses(userId, categoryId, date, pageable);

        return ApiResponse.<Page<ExpenseDTO>>builder()
                .success(true)
                .message("Expenses fetched successfully")
                .data(data)
                .build();
    }
}