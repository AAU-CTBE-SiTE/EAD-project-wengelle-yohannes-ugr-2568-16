package com.site.category_service.service;

import com.site.category_service.client.CategoryUsageClient;
import com.site.category_service.model.Category;
import com.site.category_service.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryUsageClient categoryUsageClient;

    public CategoryService(CategoryRepository categoryRepository,
                           CategoryUsageClient categoryUsageClient) {
        this.categoryRepository = categoryRepository;
        this.categoryUsageClient = categoryUsageClient;
    }

    // Create
    public Category createCategory(Category category) {

        if (category.getName() == null || category.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Category name is required"
            );
        }

        category.setName(category.getName().trim());

        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Category already exists"
            );
        }

        // New categories created by users are custom
        category.setDefault(false);

        return categoryRepository.save(category);
    }

    // Read all
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Read one
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    // Update
    public Category updateCategory(Long id, Category updatedCategory) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"
                ));

        if (updatedCategory.getName() == null ||
                updatedCategory.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Category name is required"
            );
        }

        String newName = updatedCategory.getName().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Category already exists"
            );
        }

        category.setName(newName);
        category.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(category);
    }

    // Delete
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"
                ));

        // Prevent deletion of predefined categories
        if (category.isDefault()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Default categories cannot be deleted"
            );
        }

        // Prevent deletion of categories still used by expenses or budgets
        if (categoryUsageClient.isCategoryInUse(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category is in use by expenses or budgets and cannot be deleted"
            );
        }

        // Delete custom categories
        categoryRepository.delete(category);
    }
}