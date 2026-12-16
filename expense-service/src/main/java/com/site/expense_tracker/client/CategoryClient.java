package com.site.expense_tracker.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CategoryClient {

    private final RestClient restClient;

    public CategoryClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://CATEGORY-SERVICE")
                .build();
    }

    public boolean categoryExists(Long categoryId) {
        try {
            restClient.get()
                    .uri("/api/categories/{id}", categoryId)
                    .retrieve()
                    .toBodilessEntity();
            return true;

        } catch (HttpClientErrorException.NotFound e) {
            // Category Service answered: this ID does not exist
            return false;

        } catch (RestClientException | IllegalStateException e) {
            // Category Service is down or not registered in Eureka
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Category service is unavailable. Please try again later."
            );
        }
    }
}