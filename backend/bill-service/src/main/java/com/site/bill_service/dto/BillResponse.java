package com.site.bill_service.dto;

import com.site.bill_service.model.Bill;
import com.site.bill_service.model.BillStatus;
import com.site.bill_service.model.Recurrence;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record BillResponse(
        Long id,
        String name,
        BigDecimal amount,
        LocalDate dueDate,
        Long categoryId,
        BillStatus status,
        Recurrence recurrence,
        Instant paidAt,
        Long expenseId,
        Long previousBillId,
        boolean open           // true = can still be paid or cancelled
) {
    public static BillResponse from(Bill bill) {
        return new BillResponse(
                bill.getId(),
                bill.getName(),
                bill.getAmount(),
                bill.getDueDate(),
                bill.getCategoryId(),
                bill.getStatus(),
                bill.getRecurrence(),
                bill.getPaidAt(),
                bill.getExpenseId(),
                bill.getPreviousBill() != null ? bill.getPreviousBill().getId() : null,
                bill.getStatus().isOpen()
        );
    }
}