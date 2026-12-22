package com.site.bill_service.service;

import com.site.bill_service.model.BillStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
public class BillStatusPolicy {

    private final Clock clock;
    private final int dueSoonDays;

    public BillStatusPolicy(Clock clock, @Value("${bills.due-soon-days}") int dueSoonDays) {
        this.clock = clock;
        this.dueSoonDays = dueSoonDays;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public int dueSoonDays() {
        return dueSoonDays;
    }

    // Which open status a bill with this due date should have today
    public BillStatus statusFor(LocalDate dueDate) {
        LocalDate today = today();
        if (dueDate.isBefore(today)) {
            return BillStatus.OVERDUE;                       // the date has passed
        }
        if (!dueDate.isAfter(today.plusDays(dueSoonDays))) {
            return BillStatus.DUE;                           // within 3 days (or today)
        }
        return BillStatus.UPCOMING;                          // further away
    }
}