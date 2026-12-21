package com.site.category_service.controller;

import com.site.category_service.dto.CategoryRequest;
import com.site.category_service.dto.CategoryResponse;
import com.site.category_service.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> getCategories(@AuthenticationPrincipal Jwt jwt) {
        return categoryService.getVisibleCategories(userId(jwt));
    }

    @GetMapping("/{id}")
    public CategoryResponse getCategoryById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return categoryService.getCategoryById(id, userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request,
                                           @AuthenticationPrincipal Jwt jwt) {
        return categoryService.createCustomCategory(request, userId(jwt));
    }

    @PutMapping("/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id,
                                           @Valid @RequestBody CategoryRequest request,
                                           @AuthenticationPrincipal Jwt jwt) {
        return categoryService.updateCustomCategory(id, request, userId(jwt));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        categoryService.deleteCustomCategory(id, userId(jwt));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}