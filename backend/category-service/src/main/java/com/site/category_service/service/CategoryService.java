package com.site.category_service.service;

import com.site.category_service.client.CategoryUsageClient;
import com.site.category_service.dto.CategoryRequest;
import com.site.category_service.dto.CategoryResponse;
import com.site.category_service.model.Category;
import com.site.category_service.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryUsageClient categoryUsageClient;

    public CategoryService(CategoryRepository categoryRepository,
                           CategoryUsageClient categoryUsageClient) {
        this.categoryRepository = categoryRepository;
        this.categoryUsageClient = categoryUsageClient;
    }

    // ===== Normal users =====

    @Transactional(readOnly = true)
    public List<CategoryResponse> getVisibleCategories(Long userId) {
        return categoryRepository.findVisibleTo(userId).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id, Long userId) {
        return CategoryResponse.from(findVisible(id, userId));
    }

    @Transactional
    public CategoryResponse createCustomCategory(CategoryRequest request, Long userId) {
        String name = request.name().trim();

        if (categoryRepository.isNameTakenFor(name, userId, null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }

        Category category = new Category();
        category.setName(name);
        category.setDescription(request.description());
        category.setDefault(false);     // users can only create custom categories
        category.setUserId(userId);     // owner comes from the token

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCustomCategory(Long id, CategoryRequest request, Long userId) {
        Category category = findVisible(id, userId);

        if (category.isDefault()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Default categories can only be changed by an admin");
        }

        String name = request.name().trim();
        if (categoryRepository.isNameTakenFor(name, userId, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }

        category.setName(name);
        category.setDescription(request.description());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCustomCategory(Long id, Long userId) {
        Category category = findVisible(id, userId);

        if (category.isDefault()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Default categories cannot be deleted");
        }

        if (categoryUsageClient.isCategoryInUse(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Category is in use by expenses, budgets or bills and cannot be deleted");
        }

        categoryRepository.delete(category);
    }

    // ===== Admin: shared default categories =====

    @Transactional(readOnly = true)
    public List<CategoryResponse> getDefaultCategories() {
        return categoryRepository.findByIsDefaultTrueOrderByNameAsc().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional
    public CategoryResponse createDefaultCategory(CategoryRequest request) {
        String name = request.name().trim();

        if (categoryRepository.isNameTakenAnywhere(name, null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }

        Category category = new Category();
        category.setName(name);
        category.setDescription(request.description());
        category.setDefault(true);
        category.setUserId(null);       // shared with everyone

        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateDefaultCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .filter(Category::isDefault)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Default category not found"));

        String name = request.name().trim();
        if (categoryRepository.isNameTakenAnywhere(name, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }

        category.setName(name);
        category.setDescription(request.description());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    // ===== helpers =====

    // Found only if it's a default or this user's own; otherwise 404
    private Category findVisible(Long id, Long userId) {
        return categoryRepository.findVisibleById(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"));
    }
}