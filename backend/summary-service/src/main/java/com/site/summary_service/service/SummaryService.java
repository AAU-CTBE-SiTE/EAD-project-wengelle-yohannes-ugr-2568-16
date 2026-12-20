package com.site.summary_service.service;

import com.site.summary_service.client.BudgetClient;
import com.site.summary_service.client.CategoryClient;
import com.site.summary_service.client.ExpenseClient;
import com.site.summary_service.dto.BudgetStatusResponse;
import com.site.summary_service.dto.CategoryBudgetStatus;
import com.site.summary_service.model.Budget;
import com.site.summary_service.model.Category;
import com.site.summary_service.model.Expense;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SummaryService {

    private final ExpenseClient expenseClient;
    private final BudgetClient budgetClient;
    private final CategoryClient categoryClient;

    public SummaryService(
            ExpenseClient expenseClient,
            BudgetClient budgetClient,
            CategoryClient categoryClient) {

        this.expenseClient = expenseClient;
        this.budgetClient = budgetClient;
        this.categoryClient = categoryClient;
    }

    // Calculate total expenses
    public BigDecimal getTotalExpenses() {

        List<Expense> expenses = expenseClient.getAllExpenses();

        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Calculate expenses for a specific month
    public BigDecimal getMonthlyExpenses(int month) {

        int currentYear = LocalDate.now().getYear();

        List<Expense> expenses = expenseClient.getAllExpenses();

        return expenses.stream()
                .filter(expense ->
                        expense.getDate() != null
                                && expense.getDate().getMonthValue() == month
                                && expense.getDate().getYear() == currentYear)
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Calculate monthly expenses grouped by category
    public Map<Long, BigDecimal> getMonthlyExpensesByCategory(int month) {

        int currentYear = LocalDate.now().getYear();

        return expenseClient.getAllExpenses().stream()
                .filter(expense ->
                        expense.getDate() != null
                                && expense.getDate().getMonthValue() == month
                                && expense.getDate().getYear() == currentYear
                                && expense.getCategoryId() != null)
                .collect(Collectors.groupingBy(
                        Expense::getCategoryId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Expense::getAmount,
                                BigDecimal::add
                        )
                ));
    }

    // Calculate budget status for a specific month
    public BudgetStatusResponse getBudgetStatus(int month) {

        int year = LocalDate.now().getYear();

        // 1. Get this month's expenses
        List<Expense> monthExpenses = expenseClient.getAllExpenses().stream()
                .filter(expense ->
                        expense.getDate() != null
                                && expense.getAmount() != null
                                && expense.getDate().getMonthValue() == month
                                && expense.getDate().getYear() == year)
                .toList();

        BigDecimal totalSpent = monthExpenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<Long, BigDecimal> spentByCategory = monthExpenses.stream()
                .filter(expense -> expense.getCategoryId() != null)
                .collect(Collectors.groupingBy(
                        Expense::getCategoryId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Expense::getAmount,
                                BigDecimal::add
                        )
                ));

        // 2. Get this month's budgets
        Map<Long, BigDecimal> budgetByCategory = budgetClient.getAllBudgets().stream()
                .filter(budget ->
                        budget.getCategoryId() != null
                                && budget.getAmount() != null
                                && budget.getMonth() != null
                                && budget.getMonth() == month
                                && budget.getYear() != null
                                && budget.getYear() == year)
                .collect(Collectors.groupingBy(
                        Budget::getCategoryId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Budget::getAmount,
                                BigDecimal::add
                        )
                ));

        BigDecimal totalBudget = budgetByCategory.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. Get category names
        Map<Long, String> names = categoryClient.getAllCategories().stream()
                .collect(Collectors.toMap(
                        Category::getId,
                        Category::getName,
                        (first, second) -> first
                ));

        // 4. Combine categories with spending or a budget
        Set<Long> ids = new HashSet<>(spentByCategory.keySet());
        ids.addAll(budgetByCategory.keySet());

        List<CategoryBudgetStatus> rows = ids.stream()
                .map(id -> {
                    BigDecimal spent = spentByCategory.getOrDefault(
                            id, BigDecimal.ZERO);

                    BigDecimal budget = budgetByCategory.get(id);

                    BigDecimal remaining = budget == null
                            ? null
                            : budget.subtract(spent);

                    boolean overBudget = remaining != null
                            && remaining.signum() < 0;

                    return new CategoryBudgetStatus(
                            id,
                            names.getOrDefault(
                                    id, "Deleted category #" + id),
                            spent,
                            budget,
                            remaining,
                            overBudget
                    );
                })
                .sorted(Comparator.comparing(
                        CategoryBudgetStatus::categoryName))
                .toList();

        return new BudgetStatusResponse(
                month,
                year,
                totalSpent,
                totalBudget,
                totalBudget.subtract(totalSpent),
                rows
        );
    }
}
