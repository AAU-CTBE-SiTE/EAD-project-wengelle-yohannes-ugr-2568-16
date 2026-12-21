package com.site.budget_service.service;

import com.site.budget_service.dto.BudgetRequest;
import com.site.budget_service.dto.BudgetResponse;
import com.site.budget_service.model.Budget;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.site.budget_service.repository.BudgetRepository;

import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    public List<BudgetResponse> getAllBudgets(Long userId) {
        return budgetRepository.findByUserIdOrderByYearDescMonthDesc(userId).stream()
                .map(BudgetResponse::from)
                .toList();
    }

    public BudgetResponse getBudgetById(String id, Long userId) {
        return BudgetResponse.from(findOwnedBudget(id, userId));
    }

    public BudgetResponse createBudget(BudgetRequest request, Long userId) {
        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYear(
                userId, request.categoryId(), request.month(), request.year())) {
            throw duplicate();
        }

        Budget budget = new Budget();
        budget.setUserId(userId);              // owner comes from the token
        applyRequest(budget, request);

        return BudgetResponse.from(budgetRepository.save(budget));
    }

    public BudgetResponse updateBudget(String id, BudgetRequest request, Long userId) {
        Budget budget = findOwnedBudget(id, userId);

        if (budgetRepository.existsByUserIdAndCategoryIdAndMonthAndYearAndIdNot(
                userId, request.categoryId(), request.month(), request.year(), id)) {
            throw duplicate();
        }

        applyRequest(budget, request);         // userId is never changed

        return BudgetResponse.from(budgetRepository.save(budget));
    }

    public void deleteBudget(String id, Long userId) {
        budgetRepository.delete(findOwnedBudget(id, userId));
    }

    public boolean isCategoryUsed(Long categoryId) {
        return budgetRepository.existsByCategoryId(categoryId);
    }

    // ----- helpers -----

    private Budget findOwnedBudget(String id, Long userId) {
        return budgetRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Budget not found"));
    }

    private void applyRequest(Budget budget, BudgetRequest request) {
        budget.setCategoryId(request.categoryId());
        budget.setAmount(request.amount());
        budget.setMonth(request.month());
        budget.setYear(request.year());
    }

    private ResponseStatusException duplicate() {
        return new ResponseStatusException(HttpStatus.CONFLICT,
                "You already have a budget for this category and month");
    }
}