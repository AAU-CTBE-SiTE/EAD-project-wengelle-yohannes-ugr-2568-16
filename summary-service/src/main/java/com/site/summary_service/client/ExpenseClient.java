package com.site.summary_service.client;

import com.site.summary_service.model.Expense;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class ExpenseClient {

    private final RestClient restClient;

    public ExpenseClient(
            @Value("${expense.service.url}") String expenseServiceUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(expenseServiceUrl)
                .build();
    }

    public List<Expense> getAllExpenses() {
        return restClient.get()
                .uri("/expenses")
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<List<Expense>>() {});
    }
}