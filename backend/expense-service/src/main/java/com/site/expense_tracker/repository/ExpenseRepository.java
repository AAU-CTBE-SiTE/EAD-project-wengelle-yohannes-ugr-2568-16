package com.site.expense_tracker.repository;

import com.site.expense_tracker.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // All of one user's expenses, newest first
    List<Expense> findByUserIdOrderByDateDescIdDesc(Long userId);

    // One expense, but only if it belongs to this user
    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    // One user's 5 newest expenses
    List<Expense> findTop5ByUserIdOrderByDateDescIdDesc(Long userId);

    // Is any expense (of any user) using this category? Used before deleting a category
    boolean existsByCategoryId(Long categoryId);
}