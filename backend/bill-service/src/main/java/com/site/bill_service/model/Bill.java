package com.site.bill_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bills", indexes = {
        @Index(name = "idx_bills_user_status", columnList = "userId, status"),
        @Index(name = "idx_bills_status_due", columnList = "status, dueDate")
})
@Getter
@Setter
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Owner: the "sub" claim of their JWT
    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate dueDate;

    // The category the expense will get when this bill is paid
    @Column(nullable = false)
    private Long categoryId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Recurrence recurrence = Recurrence.NONE;

    // Filled when the bill is paid
    private Instant paidAt;

    // The expense created in Expense Service when this bill was paid
    private Long expenseId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    // Recurring series: the bill this one was generated from (null for the first)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_bill_id")
    private Bill previousBill;

    // Every status change, oldest first
    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("changedAt ASC")
    private List<BillStatusHistory> history = new ArrayList<>();

    // The ONLY way to change status: it always records a history entry
    public void changeStatus(BillStatus newStatus, ChangedBy changedBy, String note) {
        BillStatusHistory entry = new BillStatusHistory();
        entry.setBill(this);
        entry.setFromStatus(this.status);   // null when the bill is first created
        entry.setToStatus(newStatus);
        entry.setChangedBy(changedBy);
        entry.setNote(note);
        history.add(entry);

        this.status = newStatus;
    }

    // Optimistic locking: if two requests change the same bill at once,
    // the second save fails instead of silently overwriting the first
    @Version
    private Long version;
}