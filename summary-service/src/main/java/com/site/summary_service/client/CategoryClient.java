package com.site.summary_service.client;

import com.site.summary_service.model.Category;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class CategoryClient {

    private final RestClient restClient;

    public CategoryClient(RestClient.Builder builder) {
        this.restClient = builder.clone()
                .baseUrl("http://CATEGORY-SERVICE")
                .build();
    }

    public List<Category> getAllCategories() {
        return restClient.get()
                .uri("/api/categories")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Category>>() {});
    }
}
