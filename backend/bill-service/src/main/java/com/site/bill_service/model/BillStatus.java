package com.site.bill_service.model;

public enum BillStatus {
    UPCOMING,
    DUE,
    OVERDUE,
    PAID,
    CANCELLED;

    // "Open" bills can still be paid or cancelled; PAID and CANCELLED are final
    public boolean isOpen() {
        return this == UPCOMING || this == DUE || this == OVERDUE;
    }
}