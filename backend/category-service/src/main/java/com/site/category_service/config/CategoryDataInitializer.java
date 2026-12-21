package com.site.category_service.config;

import com.site.category_service.model.Category;
import com.site.category_service.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CategoryDataInitializer {

    @Bean
    CommandLineRunner initializeCategories(CategoryRepository categoryRepository) {
        return args -> {
            String[][] defaultCategories = {
                    {"Food", "Food and groceries"},
                    {"Transport", "Transportation expenses"},
                    {"Housing", "Rent and housing expenses"},
                    {"Utilities", "Electricity, water and internet"},
                    {"Education", "School and learning expenses"},
                    {"Healthcare", "Medical and health expenses"},
                    {"Shopping", "Clothes and other purchases"},
                    {"Entertainment", "Movies and recreational activities"},
                    {"Personal Care", "Personal care expenses"},
                    {"Other", "Other miscellaneous expenses"}
            };

            for (String[] data : defaultCategories) {
                Category category = categoryRepository.findByNameAndUserIdIsNull(data[0])
                        .orElseGet(Category::new);

                category.setName(data[0]);
                category.setDescription(data[1]);
                category.setDefault(true);
                category.setUserId(null);   // defaults are shared by everyone

                categoryRepository.save(category);
            }
        };
    }
}