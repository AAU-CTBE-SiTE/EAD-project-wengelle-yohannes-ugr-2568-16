package com.site.bill_service.model;

// Who caused a status change: the user (pay/cancel) or the daily job
public enum ChangedBy {
    USER,
    SYSTEM
}