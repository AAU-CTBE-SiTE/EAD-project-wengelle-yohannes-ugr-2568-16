package com.site.ai_service.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

@Component
public class FinanceClient {

    private final RestClient bills;
    private final RestClient summaries;
    private final RestClient expenses;
    private final RestClient categories;

    // The load-balanced builder: finds services through Eureka and forwards the user's JWT
    public FinanceClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder) {
        this.bills = builder.clone().baseUrl("http://BILL-SERVICE").build();
        this.summaries = builder.clone().baseUrl("http://SUMMARY-SERVICE").build();
        this.expenses = builder.clone().baseUrl("http://EXPENSE-SERVICE").build();
        this.categories = builder.clone().baseUrl("http://CATEGORY-SERVICE").build();
    }

    public FinanceData.BillPage getBills(String status) {
        return bills.get()
                .uri(uri -> {
                    uri.path("/api/bills").queryParam("page", 0).queryParam("size", 50);
                    if (status != null) uri.queryParam("status", status);
                    return uri.build();
                })
                .retrieve()
                .body(FinanceData.BillPage.class);
    }

    public FinanceData.BudgetStatus getBudgetStatus(int month) {
        return summaries.get()
                .uri("/api/summaries/budget-status/{month}", month)
                .retrieve()
                .body(FinanceData.BudgetStatus.class);
    }

    public BigDecimal getTotalSpent() {
        return summaries.get()
                .uri("/api/summaries/total")
                .retrieve()
                .body(BigDecimal.class);
    }

    public List<FinanceData.Expense> getRecentExpenses() {
        return expenses.get()
                .uri("/expenses/recent")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<FinanceData.Category> getCategories() {
        return categories.get()
                .uri("/api/categories")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}