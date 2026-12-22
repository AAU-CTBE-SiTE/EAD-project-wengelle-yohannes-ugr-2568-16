package com.site.bill_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "bill_status_history")
@Getter
@Setter
public class BillStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many history entries belong to one bill
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    // null for the first entry (when the bill was created)
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BillStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillStatus toStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ChangedBy changedBy;

    @Column(nullable = false)
    private Instant changedAt = Instant.now();

    @Column(length = 255)
    private String note;
}