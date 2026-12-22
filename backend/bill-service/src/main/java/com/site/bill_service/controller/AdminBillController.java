package com.site.bill_service.controller;

import com.site.bill_service.service.BillService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequestMapping("/api/admin/bills")
public class AdminBillController {

    private final BillService billService;

    public AdminBillController(BillService billService) {
        this.billService = billService;
    }

    @PostMapping("/refresh-statuses")
    public Map<String, Integer> refreshStatuses() {
        return Map.of("changed", billService.refreshStatuses());
    }
}