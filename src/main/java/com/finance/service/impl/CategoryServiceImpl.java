package com.finance.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finance.dto.CategoryDTO;
import com.finance.dto.CategoryRequestDTO;
import com.finance.entity.Category;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.repository.CategoryRepository;
import com.finance.repository.UserRepository;
import com.finance.service.CategoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    // ✅ CREATE CATEGORY
    @Override
    @Transactional
    public CategoryDTO addCategory(Long userId, CategoryRequestDTO dto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (categoryRepository.existsByNameAndUserId(dto.getName(), userId)) {
            throw new RuntimeException("Category already exists");
        }

        Category category = Category.builder()
                .name(dto.getName())
                .user(user)
                .build();

        return mapToDTO(categoryRepository.save(category));
    }

    // ✅ GET ALL USER CATEGORIES
    @Override
    public List<CategoryDTO> getCategoriesByUser(Long userId) {

        return categoryRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ✅ GET CATEGORY BY ID
    @Override
    public CategoryDTO getCategoryById(Long userId, Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .filter(c -> c.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        return mapToDTO(category);
    }

    // ✅ MAPPER
    private CategoryDTO mapToDTO(Category category) {
        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }
}