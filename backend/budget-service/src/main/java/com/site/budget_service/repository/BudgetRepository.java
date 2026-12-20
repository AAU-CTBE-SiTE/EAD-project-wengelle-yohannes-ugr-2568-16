package com.site.budget_service.repository;

import com.site.budget_service.model.Budget;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BudgetRepository extends MongoRepository<Budget, String> {

    boolean existsByCategoryId(Long categoryId);
}