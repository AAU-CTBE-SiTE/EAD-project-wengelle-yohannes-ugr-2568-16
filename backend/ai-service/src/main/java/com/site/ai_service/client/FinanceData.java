package com.site.ai_service.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class FinanceData {

    private FinanceData() {
    }

    // From Category Service
    public record Category(Long id, String name) {}

    // From Bill Service (one item of its page)
    public record Bill(Long id, String name, BigDecimal amount, LocalDate dueDate,
                       Long categoryId, String status, String recurrence) {}

    public record BillPage(List<Bill> content, long totalElements) {}

    // From Expense Service
    public record Expense(Long id, String description, BigDecimal amount,
                          LocalDate date, Long categoryId) {}

    // From Summary Service
    public record CategoryStatus(Long categoryId, String categoryName, BigDecimal spent,
                                 BigDecimal budget, BigDecimal remaining, boolean overBudget) {}

    public record BudgetStatus(int month, int year, BigDecimal totalSpent, BigDecimal totalBudget,
                               BigDecimal remaining, List<CategoryStatus> categories) {}
}