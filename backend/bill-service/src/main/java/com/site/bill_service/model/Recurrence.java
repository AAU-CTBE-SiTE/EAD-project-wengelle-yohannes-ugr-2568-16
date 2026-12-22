package com.site.bill_service.model;

import java.time.LocalDate;

public enum Recurrence {
    NONE,
    WEEKLY,
    MONTHLY,
    YEARLY;

    // The due date of the next bill in the series
    public LocalDate next(LocalDate dueDate) {
        return switch (this) {
            case WEEKLY -> dueDate.plusWeeks(1);
            case MONTHLY -> dueDate.plusMonths(1);
            case YEARLY -> dueDate.plusYears(1);
            case NONE -> throw new IllegalStateException("A one-time bill has no next date");
        };
    }
}