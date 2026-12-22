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
    private final RestClient billClient;

    public CategoryUsageClient(RestClient.Builder builder) {
        this.expenseClient = builder.clone().baseUrl("http://EXPENSE-SERVICE").build();
        this.budgetClient = builder.clone().baseUrl("http://BUDGET-SERVICE").build();
        this.billClient = builder.clone().baseUrl("http://BILL-SERVICE").build();
    }

    // Asks every service that uses categories whether this one is in use
    public boolean isCategoryInUse(Long categoryId) {
        try {
            return isUsed(expenseClient, "/expenses/category/{id}/in-use", categoryId)
                    || isUsed(budgetClient, "/api/budgets/category/{id}/in-use", categoryId)
                    || isUsed(billClient, "/api/bills/category/{id}/in-use", categoryId);

        } catch (RestClientException | IllegalStateException e) {
            // If we can't check, refuse to delete rather than risk leaving broken data
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Cannot check whether the category is in use. Please try again later.");
        }
    }

    private boolean isUsed(RestClient client, String path, Long categoryId) {
        Boolean used = client.get().uri(path, categoryId).retrieve().body(Boolean.class);
        return Boolean.TRUE.equals(used);
    }
}