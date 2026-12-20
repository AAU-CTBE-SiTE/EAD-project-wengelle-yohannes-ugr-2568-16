
package com.site.summary_service.client;

import com.site.summary_service.model.Budget;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class BudgetClient {

    private final RestClient restClient;

    public BudgetClient(RestClient.Builder builder) {
        this.restClient = builder.clone()
                .baseUrl("http://BUDGET-SERVICE")
                .build();
    }

    public List<Budget> getAllBudgets() {
        return restClient.get()
                .uri("/api/budgets")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Budget>>() {});
    }
}
