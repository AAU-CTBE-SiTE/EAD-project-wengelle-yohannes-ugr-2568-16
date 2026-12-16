package com.site.summary_service.dto;

import java.math.BigDecimal;

public record CategoryBudgetStatus(
        Long categoryId,
        String categoryName,
        BigDecimal spent,
        BigDecimal budget,
        BigDecimal remaining,
        boolean overBudget
) {}
