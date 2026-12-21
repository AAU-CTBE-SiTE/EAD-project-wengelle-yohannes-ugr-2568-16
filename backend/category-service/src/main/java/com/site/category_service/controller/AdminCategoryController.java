package com.site.category_service.controller;

import com.site.category_service.dto.CategoryRequest;
import com.site.category_service.dto.CategoryResponse;
import com.site.category_service.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Everything under /api/admin/** requires the ADMIN role
// (checked by the gateway AND by this service's SecurityConfig)
@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> getDefaultCategories() {
        return categoryService.getDefaultCategories();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createDefaultCategory(@Valid @RequestBody CategoryRequest request) {
        return categoryService.createDefaultCategory(request);
    }

    @PutMapping("/{id}")
    public CategoryResponse updateDefaultCategory(@PathVariable Long id,
                                                  @Valid @RequestBody CategoryRequest request) {
        return categoryService.updateDefaultCategory(id, request);
    }
}