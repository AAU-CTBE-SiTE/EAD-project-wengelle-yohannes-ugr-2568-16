package com.site.bill_service.service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BillStatusScheduler {

    private final BillService billService;

    public BillStatusScheduler(BillService billService) {
        this.billService = billService;
    }

    // Every day at 00:05
    @Scheduled(cron = "0 5 0 * * *")
    public void dailyRefresh() {
        billService.refreshStatuses();
    }

    // Also once when the service starts, in case it was off at midnight
    @EventListener(ApplicationReadyEvent.class)
    public void refreshOnStartup() {
        billService.refreshStatuses();
    }
}