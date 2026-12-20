package com.site.category_service.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CategoryUsageClient {

    private final RestClient expenseClient;
    private final RestClient budgetClient;

    // clone() gives each client its own copy of the shared builder
    public CategoryUsageClient(RestClient.Builder builder) {
        this.expenseClient = builder.clone().baseUrl("http://EXPENSE-SERVICE").build();
        this.budgetClient = builder.clone().baseUrl("http://BUDGET-SERVICE").build();
    }

    // Asks Expense Service and Budget Service whether this category is used
    public boolean isCategoryInUse(Long categoryId) {
        try {
            Boolean usedByExpenses = expenseClient.get()
                    .uri("/expenses/category/{id}/in-use", categoryId)
                    .retrieve()
                    .body(Boolean.class);

            Boolean usedByBudgets = budgetClient.get()
                    .uri("/api/budgets/category/{id}/in-use", categoryId)
                    .retrieve()
                    .body(Boolean.class);

            return Boolean.TRUE.equals(usedByExpenses) || Boolean.TRUE.equals(usedByBudgets);

        } catch (RestClientException | IllegalStateException e) {

            // If we can't check, refuse to delete rather than risk leaving broken data
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Cannot check whether the category is in use. Please try again later."
            );
        }
    }
}