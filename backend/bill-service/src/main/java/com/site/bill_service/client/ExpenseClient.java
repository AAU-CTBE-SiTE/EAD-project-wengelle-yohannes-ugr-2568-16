package com.site.bill_service.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class ExpenseClient {

    // What we send to Expense Service (matches its ExpenseRequest)
    public record NewExpense(String description, BigDecimal amount, LocalDate date, Long categoryId) {}

    // The part of Expense Service's response we need
    public record CreatedExpense(Long id) {}

    private final RestClient restClient;

    public ExpenseClient(RestClient.Builder builder) {
        this.restClient = builder.clone()
                .baseUrl("http://EXPENSE-SERVICE")
                .build();
    }

    // Creates the expense; the user's token is forwarded automatically (RestClientConfig)
    public Long createExpense(NewExpense expense) {
        try {
            CreatedExpense created = restClient.post()
                    .uri("/expenses")
                    .body(expense)
                    .retrieve()
                    .body(CreatedExpense.class);
            return created.id();
        } catch (HttpClientErrorException e) {
            // Expense Service said no (e.g. the category no longer exists)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The expense could not be created. Check the bill's category.");
        }
        // Timeouts / service down -> RestClientException -> 503 by GlobalExceptionHandler
    }

    // Compensation: undo an expense we created
    public void deleteExpense(Long expenseId) {
        restClient.delete()
                .uri("/expenses/{id}", expenseId)
                .retrieve()
                .toBodilessEntity();
    }
}