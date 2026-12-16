package com.site.summary_service.dto;

import java.math.BigDecimal;
import java.util.List;

public record BudgetStatusResponse(
        int month,
        int year,
        BigDecimal totalSpent,
        BigDecimal totalBudget,
        BigDecimal remaining,
        List<CategoryBudgetStatus> categories
) {}
