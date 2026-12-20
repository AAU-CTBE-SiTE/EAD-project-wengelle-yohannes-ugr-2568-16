package com.site.expense_tracker.service;

import com.site.expense_tracker.client.CategoryClient;
import com.site.expense_tracker.model.Expense;
import com.site.expense_tracker.repository.ExpenseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryClient categoryClient;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            CategoryClient categoryClient) {

        this.expenseRepository = expenseRepository;
        this.categoryClient = categoryClient;
    }

    // Validate category
    private void validateCategory(Long categoryId) {

        if (categoryId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category ID is required"
            );
        }

        if (!categoryClient.categoryExists(categoryId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid category ID"
            );
        }
    }

    // Create
    public Expense addExpense(Expense expense) {

        validateCategory(expense.getCategoryId());

        return expenseRepository.save(expense);
    }

    // Read all
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    // Read the 5 most recent
    public List<Expense> getRecentExpenses() {
        return expenseRepository.findTop5ByOrderByDateDescIdDesc();
    }

    public boolean isCategoryUsed(Long categoryId) {
        return expenseRepository.existsByCategoryId(categoryId);
    }

    // Read one
    public Optional<Expense> getExpenseById(Long id) {
        return expenseRepository.findById(id);
    }

    // Update
    public Expense updateExpense(Long id, Expense updatedExpense) {

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found"
                ));

        validateCategory(updatedExpense.getCategoryId());

        expense.setDescription(updatedExpense.getDescription());
        expense.setAmount(updatedExpense.getAmount());
        expense.setDate(updatedExpense.getDate());
        expense.setCategoryId(updatedExpense.getCategoryId());

        return expenseRepository.save(expense);
    }

    // Delete
    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }
}