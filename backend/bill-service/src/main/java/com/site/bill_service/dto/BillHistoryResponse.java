package com.site.bill_service.dto;

import com.site.bill_service.model.BillStatus;
import com.site.bill_service.model.BillStatusHistory;
import com.site.bill_service.model.ChangedBy;

import java.time.Instant;

public record BillHistoryResponse(
        BillStatus fromStatus,
        BillStatus toStatus,
        ChangedBy changedBy,
        Instant changedAt,
        String note
) {
    public static BillHistoryResponse from(BillStatusHistory h) {
        return new BillHistoryResponse(
                h.getFromStatus(), h.getToStatus(), h.getChangedBy(), h.getChangedAt(), h.getNote());
    }
}