
package com.site.summary_service.client;

import com.site.summary_service.model.Expense;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class ExpenseClient {

    private final RestClient restClient;

    public ExpenseClient(RestClient.Builder builder) {
        this.restClient = builder.clone()
                .baseUrl("http://EXPENSE-SERVICE")
                .build();
    }

    public List<Expense> getAllExpenses() {
        return restClient.get()
                .uri("/expenses")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Expense>>() {});
    }
}
