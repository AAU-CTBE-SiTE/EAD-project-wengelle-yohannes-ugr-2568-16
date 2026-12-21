package com.site.expense_tracker.controller;

import com.site.expense_tracker.dto.ExpenseRequest;
import com.site.expense_tracker.dto.ExpenseResponse;
import com.site.expense_tracker.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public List<ExpenseResponse> getAllExpenses(@AuthenticationPrincipal Jwt jwt) {
        return expenseService.getAllExpenses(userId(jwt));
    }

    @GetMapping("/recent")
    public List<ExpenseResponse> getRecentExpenses(@AuthenticationPrincipal Jwt jwt) {
        return expenseService.getRecentExpenses(userId(jwt));
    }

    @GetMapping("/{id}")
    public ExpenseResponse getExpenseById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return expenseService.getExpenseById(id, userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse addExpense(@Valid @RequestBody ExpenseRequest request,
                                      @AuthenticationPrincipal Jwt jwt) {
        return expenseService.addExpense(request, userId(jwt));
    }

    @PutMapping("/{id}")
    public ExpenseResponse updateExpense(@PathVariable Long id,
                                         @Valid @RequestBody ExpenseRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return expenseService.updateExpense(id, request, userId(jwt));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        expenseService.deleteExpense(id, userId(jwt));
    }

    // Used by Category Service before deleting a category
    @GetMapping("/category/{categoryId}/in-use")
    public boolean isCategoryUsed(@PathVariable Long categoryId) {
        return expenseService.isCategoryUsed(categoryId);
    }

    // The logged-in user's ID is the token's "sub" claim
    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}