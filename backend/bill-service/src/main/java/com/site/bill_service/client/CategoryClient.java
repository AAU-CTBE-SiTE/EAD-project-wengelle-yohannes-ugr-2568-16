package com.site.bill_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class CategoryClient {

    private final RestClient restClient;

    public CategoryClient(RestClient.Builder builder) {
        this.restClient = builder.clone()
                .baseUrl("http://CATEGORY-SERVICE")
                .build();
    }

    // true if the user can see this category (a default or their own custom one)
    public boolean categoryExists(Long categoryId) {
        try {
            restClient.get()
                    .uri("/api/categories/{id}", categoryId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        }
        // Other failures -> RestClientException -> 503 by GlobalExceptionHandler
    }
}