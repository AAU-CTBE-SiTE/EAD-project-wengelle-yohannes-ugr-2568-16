package com.site.budget_service.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "budgets")
@Getter
@Setter
public class Budget {

    @Id
    private String id;

    // Who owns this budget (the "sub" claim of their JWT)
    private Long userId;

    private Long categoryId;

    private BigDecimal amount;

    private Integer month;

    private Integer year;
}