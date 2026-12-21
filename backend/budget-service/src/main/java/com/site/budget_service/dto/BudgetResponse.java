package com.site.budget_service.dto;

import com.site.budget_service.model.Budget;

import java.math.BigDecimal;

public record BudgetResponse(
        String id,
        Long categoryId,
        BigDecimal amount,
        Integer month,
        Integer year
) {
    public static BudgetResponse from(Budget budget) {
        return new BudgetResponse(
                budget.getId(),
                budget.getCategoryId(),
                budget.getAmount(),
                budget.getMonth(),
                budget.getYear()
        );
    }
}