package com.site.bill_service.dto;

import com.site.bill_service.model.Bill;

import java.util.List;

public record BillDetailResponse(
        BillResponse bill,
        List<BillHistoryResponse> history
) {
    public static BillDetailResponse from(Bill bill) {
        return new BillDetailResponse(
                BillResponse.from(bill),
                bill.getHistory().stream().map(BillHistoryResponse::from).toList()
        );
    }
}