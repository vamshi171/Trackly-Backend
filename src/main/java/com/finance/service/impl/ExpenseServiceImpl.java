package com.finance.service.impl;

import java.time.LocalDate;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finance.dto.ExpenseDTO;
import com.finance.dto.ExpenseRequestDTO;
import com.finance.entity.Category;
import com.finance.entity.Expense;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.repository.CategoryRepository;
import com.finance.repository.ExpenseRepository;
import com.finance.repository.UserRepository;
import com.finance.service.ExpenseService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    // ✅ CREATE
    @Override
    @Transactional
    public ExpenseDTO addExpense(Long userId, ExpenseRequestDTO dto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Category category = categoryRepository
                .findById(dto.getCategoryId())
                .filter(c -> c.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Invalid category"));

        Expense expense = Expense.builder()
                .title(dto.getTitle())
                .amount(dto.getAmount())
                .category(category)
                .user(user)
                .type(dto.getType()) // DTO should already have enum
                .note(dto.getNote())
                .date(dto.getDate()) // DTO should already have LocalDate
                .build();

        return mapToDTO(expenseRepository.save(expense));
    }

    // ✅ GET
    @Override
    public ExpenseDTO getExpenseById(Long userId, Long expenseId) {

        Expense expense = expenseRepository.findById(expenseId)
                .filter(e -> e.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        return mapToDTO(expense);
    }

    // ✅ UPDATE
    @Override
    @Transactional
    public ExpenseDTO updateExpense(Long userId, Long expenseId, ExpenseRequestDTO dto) {

        Expense existing = expenseRepository.findById(expenseId)
                .filter(e -> e.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .filter(c -> c.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Invalid category"));

        existing.setTitle(dto.getTitle());
        existing.setAmount(dto.getAmount());
        existing.setCategory(category);
        existing.setType(dto.getType());
        existing.setNote(dto.getNote());
        existing.setDate(dto.getDate());

        return mapToDTO(existing);
    }

    // ✅ DELETE
    @Override
    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {

        Expense expense = expenseRepository.findById(expenseId)
                .filter(e -> e.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        expenseRepository.delete(expense);
    }

    // ✅ FILTER + PAGINATION
    @Override
    public Page<ExpenseDTO> getExpenses(Long userId, Long categoryId, LocalDate date, Pageable pageable) {

        Page<Expense> page = expenseRepository.findWithFilters(userId, categoryId, date, pageable);

        return page.map(this::mapToDTO);
    }

    // ✅ MAPPER
    private ExpenseDTO mapToDTO(Expense e) {
        return ExpenseDTO.builder()
                .id(e.getId())
                .title(e.getTitle())
                .amount(e.getAmount())
                .categoryName(e.getCategory().getName())
                .type(e.getType())
                .date(e.getDate())
                .build();
    }
}