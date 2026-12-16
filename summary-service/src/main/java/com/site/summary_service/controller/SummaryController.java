package com.site.summary_service.controller;

import com.site.summary_service.service.SummaryService;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import com.site.summary_service.dto.BudgetStatusResponse;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/summaries")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping("/total")
    public BigDecimal getTotalExpenses() {
        return summaryService.getTotalExpenses();
    }

    @GetMapping("/monthly/{month}/by-category")
    public ResponseEntity<Map<Long, BigDecimal>> getMonthlyByCategory(
            @PathVariable int month) {

        if (month < 1 || month > 12) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                summaryService.getMonthlyExpensesByCategory(month)
        );
    }


    @GetMapping("/monthly/{month}")
    public ResponseEntity<BigDecimal> getMonthlyExpenses(
            @PathVariable int month) {

        if (month < 1 || month > 12) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                summaryService.getMonthlyExpenses(month)
        );
    }


    @GetMapping("/budget-status/{month}")
    public ResponseEntity<BudgetStatusResponse> getBudgetStatus(
            @PathVariable int month) {

        if (month < 1 || month > 12) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                summaryService.getBudgetStatus(month)
        );
    }
}