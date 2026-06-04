package com.drinkmart.service;

import com.drinkmart.dto.CategoryRequest;
import com.drinkmart.dto.CategoryResponse;
import com.drinkmart.entity.Category;
import com.drinkmart.exception.DuplicateResourceException;
import com.drinkmart.exception.ResourceNotFoundException;
import com.drinkmart.mapper.EntityMapper;
import com.drinkmart.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Category management service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(mapper::toCategoryResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return mapper.toCategoryResponse(category);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByCategoryName(request.getCategoryName())) {
            throw new DuplicateResourceException("Category '" + request.getCategoryName() + "' already exists");
        }

        Category category = mapper.toCategoryEntity(request);
        category = categoryRepository.save(category);
        log.info("Category created: {}", category.getCategoryName());
        return mapper.toCategoryResponse(category);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        // Check if new name conflicts with another category
        categoryRepository.findByCategoryName(request.getCategoryName())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new DuplicateResourceException("Category '" + request.getCategoryName() + "' already exists");
                    }
                });

        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        category = categoryRepository.save(category);
        log.info("Category updated: {}", category.getCategoryName());
        return mapper.toCategoryResponse(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        if (!category.getProducts().isEmpty()) {
            throw new IllegalArgumentException("Cannot delete category with existing products. Remove products first.");
        }

        categoryRepository.delete(category);
        log.info("Category deleted: {}", category.getCategoryName());
    }
}
