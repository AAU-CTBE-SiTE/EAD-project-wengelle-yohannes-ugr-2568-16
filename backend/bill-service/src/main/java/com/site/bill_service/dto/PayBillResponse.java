package com.site.bill_service.dto;

// The result of paying: the paid bill, plus the next bill if it was recurring
public record PayBillResponse(
        BillResponse paidBill,
        BillResponse nextBill   // null for one-time bills
) {
}