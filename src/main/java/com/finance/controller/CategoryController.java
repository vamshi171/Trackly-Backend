package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.CategoryDTO;
import com.finance.dto.CategoryRequestDTO;
import com.finance.service.CategoryService;
import com.finance.service.UserService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService;

    // ✅ CREATE CATEGORY
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryDTO>> addCategory(
            @Valid @RequestBody CategoryRequestDTO request
    ) {
        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();
        
        CategoryDTO dto = categoryService.addCategory(userId, request);

        return ResponseEntity.ok(
            ApiResponse.<CategoryDTO>builder()
                .success(true)
                .message("Category created successfully")
                .data(dto)
                .timestamp(LocalDateTime.now())
                .build()
        );
    }

    // ✅ GET ALL USER CATEGORIES
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getCategories() {
        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();
        
        List<CategoryDTO> dto = categoryService.getCategoriesByUser(userId);

        return ResponseEntity.ok(
            ApiResponse.<List<CategoryDTO>>builder()
                .success(true)
                .message("Categories retrieved successfully")
                .data(dto)
                .build()
        );
    }

    // ✅ GET CATEGORY BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryDTO>> getCategoryById(
            @PathVariable Long id
    ) {
        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userService.getUserByUsername(username).getId();
        
        CategoryDTO dto = categoryService.getCategoryById(userId, id);

        return ResponseEntity.ok(
            ApiResponse.<CategoryDTO>builder()
                .success(true)
                .message("Category retrieved successfully")
                .data(dto)
                .build()
        );
    }
}