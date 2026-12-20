package com.site.budget_service.service;

import com.site.budget_service.model.Budget;
import com.site.budget_service.repository.BudgetRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    public Budget createBudget(Budget budget) {
        return budgetRepository.save(budget);
    }

    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    public Optional<Budget> getBudgetById(String id) {
        return budgetRepository.findById(id);
    }

    public boolean isCategoryUsed(Long categoryId) {
        return budgetRepository.existsByCategoryId(categoryId);
    }

    public Budget updateBudget(String id, Budget updatedBudget) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        budget.setCategoryId(updatedBudget.getCategoryId());
        budget.setAmount(updatedBudget.getAmount());
        budget.setMonth(updatedBudget.getMonth());
        budget.setYear(updatedBudget.getYear());

        return budgetRepository.save(budget);
    }

    public void deleteBudget(String id) {
        budgetRepository.deleteById(id);
    }
}