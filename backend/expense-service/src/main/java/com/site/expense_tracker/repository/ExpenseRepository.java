package com.site.expense_tracker.repository;

import com.site.expense_tracker.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findTop5ByOrderByDateDescIdDesc();

    boolean existsByCategoryId(Long categoryId);
}