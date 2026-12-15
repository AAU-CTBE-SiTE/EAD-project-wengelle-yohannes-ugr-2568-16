package com.site.budget_service.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "budgets")
public class Budget {

    @Id
    private String id;

    private Long categoryId;

    private BigDecimal amount;

    private Integer month;

    private Integer year;
}
