package com.site.expense_tracker.service;

import com.site.expense_tracker.client.CategoryClient;
import com.site.expense_tracker.dto.ExpenseRequest;
import com.site.expense_tracker.dto.ExpenseResponse;
import com.site.expense_tracker.model.Expense;
import com.site.expense_tracker.repository.ExpenseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryClient categoryClient;

    public ExpenseService(ExpenseRepository expenseRepository, CategoryClient categoryClient) {
        this.expenseRepository = expenseRepository;
        this.categoryClient = categoryClient;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAllExpenses(Long userId) {
        return expenseRepository.findByUserIdOrderByDateDescIdDesc(userId).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getRecentExpenses(Long userId) {
        return expenseRepository.findTop5ByUserIdOrderByDateDescIdDesc(userId).stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long id, Long userId) {
        return ExpenseResponse.from(findOwnedExpense(id, userId));
    }

    @Transactional
    public ExpenseResponse addExpense(ExpenseRequest request, Long userId) {
        validateCategory(request.categoryId());

        Expense expense = new Expense();
        expense.setUserId(userId);                 // owner comes from the token
        applyRequest(expense, request);

        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request, Long userId) {
        Expense expense = findOwnedExpense(id, userId);
        validateCategory(request.categoryId());

        applyRequest(expense, request);            // userId is never changed

        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional
    public void deleteExpense(Long id, Long userId) {
        expenseRepository.delete(findOwnedExpense(id, userId));
    }

    @Transactional(readOnly = true)
    public boolean isCategoryUsed(Long categoryId) {
        return expenseRepository.existsByCategoryId(categoryId);
    }

    // ----- helpers -----

    // Finds the expense only if this user owns it; otherwise 404
    private Expense findOwnedExpense(Long id, Long userId) {
        return expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Expense not found"));
    }

    private void applyRequest(Expense expense, ExpenseRequest request) {
        expense.setDescription(request.description().trim());
        expense.setAmount(request.amount());
        expense.setDate(request.date());
        expense.setCategoryId(request.categoryId());
    }

    private void validateCategory(Long categoryId) {
        if (!categoryClient.categoryExists(categoryId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category ID");
        }
    }
}