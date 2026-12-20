package com.site.summary_service.model;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Budget {

    private String id;
    private Long categoryId;
    private BigDecimal amount;
    private Integer month;
    private Integer year;
}
