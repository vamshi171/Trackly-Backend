package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.ExpenseDTO;
import com.finance.dto.UserDTO;
import com.finance.entity.Expense;
import com.finance.entity.User;
import com.finance.repository.ExpenseRepository;
import com.finance.repository.UserRepository;
import com.finance.security.Role;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    /**
     * GET /api/admin/users - Get all users (paginated)
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users = userRepository.findAll(pageable);
        Page<UserDTO> userDTOs = users.map(this::convertToUserDTO);

        return ResponseEntity.ok(
            ApiResponse.<Page<UserDTO>>builder()
                .success(true)
                .message("Users retrieved successfully")
                .data(userDTOs)
                .build()
        );
    }

    /**
     * DELETE /api/admin/users/{id} - Delete a user
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        userRepository.delete(user);

        return ResponseEntity.ok(
            ApiResponse.<String>builder()
                .success(true)
                .message("User deleted successfully")
                .data("User ID: " + id)
                .build()
        );
    }

    /**
     * GET /api/admin/expenses - Get all expenses (system-wide)
     */
    @GetMapping("/expenses")
    public ResponseEntity<ApiResponse<List<ExpenseDTO>>> getAllExpenses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Expense> expenses = expenseRepository.findAll(pageable);
        List<ExpenseDTO> expenseDTOs = expenses.stream()
            .map(this::convertToExpenseDTO)
            .collect(Collectors.toList());

        return ResponseEntity.ok(
            ApiResponse.<List<ExpenseDTO>>builder()
                .success(true)
                .message("All expenses retrieved successfully")
                .data(expenseDTOs)
                .build()
        );
    }

    /**
     * GET /api/admin/analytics - Get global system analytics
     */
    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGlobalAnalytics() {
        
        long totalUsers = userRepository.count();
        long totalExpenses = expenseRepository.count();

        // Calculate total expense amount
        List<Expense> allExpenses = expenseRepository.findAll();
        BigDecimal totalAmount = allExpenses.stream()
            .map(Expense::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalUsers", totalUsers);
        analytics.put("totalExpenses", totalExpenses);
        analytics.put("totalAmount", totalAmount);
        analytics.put("averageExpensePerUser", 
            totalUsers > 0 ? totalExpenses / (double) totalUsers : 0);

        return ResponseEntity.ok(
            ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Global analytics retrieved successfully")
                .data(analytics)
                .build()
        );
    }

    /**
     * GET /api/admin/users/{userId} - Get specific user details
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserDetails(@PathVariable Long userId) {
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(
            ApiResponse.<UserDTO>builder()
                .success(true)
                .message("User details retrieved successfully")
                .data(convertToUserDTO(user))
                .build()
        );
    }

    /**
     * 🔥 PUT /api/admin/users/{userId}/promote - Promote user to ADMIN
     * Only admins can promote other users
     */
    @PutMapping("/users/{userId}/promote")
    public ResponseEntity<ApiResponse<UserDTO>> promoteUserToAdmin(@PathVariable Long userId) {
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if already admin
        if (user.getRole() == Role.ADMIN) {
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserDTO>builder()
                    .success(false)
                    .message("User is already an ADMIN")
                    .build()
            );
        }

        // Promote to ADMIN
        user.setRole(Role.ADMIN);
        User promotedUser = userRepository.save(user);

        return ResponseEntity.ok(
            ApiResponse.<UserDTO>builder()
                .success(true)
                .message("User promoted to ADMIN successfully")
                .data(convertToUserDTO(promotedUser))
                .build()
        );
    }

    /**
     * 🔥 PUT /api/admin/users/{userId}/demote - Demote user from ADMIN to USER
     * Only admins can demote users
     */
    @PutMapping("/users/{userId}/demote")
    public ResponseEntity<ApiResponse<UserDTO>> demoteUserToNormal(@PathVariable Long userId) {
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if already user
        if (user.getRole() == Role.USER) {
            return ResponseEntity.badRequest().body(
                ApiResponse.<UserDTO>builder()
                    .success(false)
                    .message("User is already a regular USER")
                    .build()
            );
        }

        // Demote to USER
        user.setRole(Role.USER);
        User demotedUser = userRepository.save(user);

        return ResponseEntity.ok(
            ApiResponse.<UserDTO>builder()
                .success(true)
                .message("User demoted to USER successfully")
                .data(convertToUserDTO(demotedUser))
                .build()
        );
    }

    /**
     * GET /api/admin/dashboard - Admin dashboard info
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminDashboard() {
        
        long totalUsers = userRepository.count();
        long totalAdmins = userRepository.findAll().stream()
            .filter(u -> u.getRole() == Role.ADMIN)
            .count();
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalUsers", totalUsers);
        dashboard.put("totalAdmins", totalAdmins);
        dashboard.put("regularUsers", totalUsers - totalAdmins);

        return ResponseEntity.ok(
            ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Admin dashboard retrieved successfully")
                .data(dashboard)
                .build()
        );
    }

    // ✅ Helper methods
    private UserDTO convertToUserDTO(User user) {
        return UserDTO.builder()
            .id(user.getId())
            .name(user.getName())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole().toString())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }

    private ExpenseDTO convertToExpenseDTO(Expense expense) {
        return ExpenseDTO.builder()
            .id(expense.getId())
            .title(expense.getTitle())
            .amount(expense.getAmount())
            .type(expense.getType())
            .note(expense.getNote())
            .date(expense.getDate())
            .categoryId(expense.getCategory().getId())
            .categoryName(expense.getCategory().getName())
            .userId(expense.getUser().getId())
            .username(expense.getUser().getUsername())
            .createdAt(expense.getCreatedAt())
            .updatedAt(expense.getUpdatedAt())
            .build();
    }
}
