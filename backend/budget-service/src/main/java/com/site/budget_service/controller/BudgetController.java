package com.site.budget_service.controller;

import com.site.budget_service.dto.BudgetRequest;
import com.site.budget_service.dto.BudgetResponse;
import com.site.budget_service.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public List<BudgetResponse> getAllBudgets(@AuthenticationPrincipal Jwt jwt) {
        return budgetService.getAllBudgets(userId(jwt));
    }

    @GetMapping("/{id}")
    public BudgetResponse getBudgetById(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        return budgetService.getBudgetById(id, userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse createBudget(@Valid @RequestBody BudgetRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        return budgetService.createBudget(request, userId(jwt));
    }

    @PutMapping("/{id}")
    public BudgetResponse updateBudget(@PathVariable String id,
                                       @Valid @RequestBody BudgetRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        return budgetService.updateBudget(id, request, userId(jwt));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBudget(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        budgetService.deleteBudget(id, userId(jwt));
    }

    // Used by Category Service before deleting a category
    @GetMapping("/category/{categoryId}/in-use")
    public boolean isCategoryUsed(@PathVariable Long categoryId) {
        return budgetService.isCategoryUsed(categoryId);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}