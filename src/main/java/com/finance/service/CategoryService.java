package com.finance.service;

import java.util.List;

import com.finance.dto.CategoryDTO;
import com.finance.dto.CategoryRequestDTO;

public interface CategoryService {

    // ✅ Create category (user-based)
    CategoryDTO addCategory(Long userId, CategoryRequestDTO dto);

    // ✅ Get all categories of a user
    List<CategoryDTO> getCategoriesByUser(Long userId);

    // ✅ Get single category (ownership validation)
    CategoryDTO getCategoryById(Long userId, Long categoryId);
}