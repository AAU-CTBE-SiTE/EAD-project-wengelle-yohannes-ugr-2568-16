package com.site.budget_service.repository;

import com.site.budget_service.model.Budget;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends MongoRepository<Budget, String> {

    // All of one user's budgets, newest month first
    List<Budget> findByUserIdOrderByYearDescMonthDesc(Long userId);

    // One budget, only if it belongs to this user
    Optional<Budget> findByIdAndUserId(String id, Long userId);

    // Does this user already have a budget for this category and month? (on create)
    boolean existsByUserIdAndCategoryIdAndMonthAndYear(
            Long userId, Long categoryId, Integer month, Integer year);

    // Same check on update, ignoring the budget being edited
    boolean existsByUserIdAndCategoryIdAndMonthAndYearAndIdNot(
            Long userId, Long categoryId, Integer month, Integer year, String id);

    // Is any budget (of any user) using this category? Used before deleting a category
    boolean existsByCategoryId(Long categoryId);
}