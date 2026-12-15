package com.site.summary_service.service;

import com.site.summary_service.client.ExpenseClient;
import com.site.summary_service.model.Expense;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class SummaryService {

    private final ExpenseClient expenseClient;

    public SummaryService(ExpenseClient expenseClient) {
        this.expenseClient = expenseClient;
    }

    public BigDecimal getTotalExpenses() {
        List<Expense> expenses = expenseClient.getAllExpenses();

        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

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
}