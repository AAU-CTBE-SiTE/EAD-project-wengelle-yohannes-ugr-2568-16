package com.site.bill_service.service;

import com.site.bill_service.client.CategoryClient;
import com.site.bill_service.client.ExpenseClient;
import com.site.bill_service.dto.*;
import com.site.bill_service.model.Bill;
import com.site.bill_service.model.BillStatus;
import com.site.bill_service.model.ChangedBy;
import com.site.bill_service.model.Recurrence;
import com.site.bill_service.repository.BillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class BillService {

    private static final Logger log = LoggerFactory.getLogger(BillService.class);
    private static final int MAX_PAGE_SIZE = 50;

    private final BillRepository billRepository;
    private final BillStatusPolicy statusPolicy;
    private final ExpenseClient expenseClient;
    private final CategoryClient categoryClient;

    public BillService(BillRepository billRepository,
                       BillStatusPolicy statusPolicy,
                       ExpenseClient expenseClient,
                       CategoryClient categoryClient) {
        this.billRepository = billRepository;
        this.statusPolicy = statusPolicy;
        this.expenseClient = expenseClient;
        this.categoryClient = categoryClient;
    }

    // ===== Reading =====

    @Transactional(readOnly = true)
    public PageResponse<BillResponse> getBills(Long userId, BillStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by("dueDate").ascending().and(Sort.by("id").ascending())
        );

        Page<Bill> bills = (status == null)
                ? billRepository.findByUserId(userId, pageable)
                : billRepository.findByUserIdAndStatus(userId, status, pageable);

        return PageResponse.from(bills.map(BillResponse::from));
    }

    @Transactional(readOnly = true)
    public BillDetailResponse getBill(Long id, Long userId) {
        return BillDetailResponse.from(findOwnedBill(id, userId));
    }

    // ===== Creating and editing =====

    @Transactional
    public BillResponse createBill(BillRequest request, Long userId) {
        validateCategory(request.categoryId());

        Bill bill = new Bill();
        bill.setUserId(userId);
        applyRequest(bill, request);
        bill.changeStatus(statusPolicy.statusFor(bill.getDueDate()), ChangedBy.USER, "Bill created");

        return BillResponse.from(billRepository.save(bill));
    }

    @Transactional
    public BillResponse updateBill(Long id, BillRequest request, Long userId) {
        Bill bill = findOwnedBill(id, userId);
        requireOpen(bill, "edited");
        validateCategory(request.categoryId());

        applyRequest(bill, request);

        BillStatus newStatus = statusPolicy.statusFor(bill.getDueDate());
        if (newStatus != bill.getStatus()) {
            bill.changeStatus(newStatus, ChangedBy.USER, "Due date changed");
        }

        return BillResponse.from(billRepository.save(bill));
    }

    // ===== State changes by the user =====

    /**
     * Pays a bill:
     *  1. creates an expense in Expense Service (remote call, user's token forwarded)
     *  2. marks the bill PAID and links the expense
     *  3. for recurring bills, creates the next bill
     * If step 2 or 3 fails after the expense exists, the expense is deleted again
     * (compensating action), so the two services don't disagree.
     */
    @Transactional
    public PayBillResponse payBill(Long id, Long userId) {
        Bill bill = findOwnedBill(id, userId);
        requireOpen(bill, "paid");

        // 1. Remote call first: if it fails, nothing here has changed yet
        Long expenseId = expenseClient.createExpense(new ExpenseClient.NewExpense(
                "Bill: " + bill.getName(),
                bill.getAmount(),
                statusPolicy.today(),
                bill.getCategoryId()
        ));

        try {
            // 2. Mark the bill as paid
            bill.setExpenseId(expenseId);
            bill.setPaidAt(Instant.now());
            bill.changeStatus(BillStatus.PAID, ChangedBy.USER, "Paid (expense #" + expenseId + ")");
            billRepository.saveAndFlush(bill);   // flush now, so a conflict shows up here

            // 3. Recurring: create the next bill in the series
            Bill next = null;
            if (bill.getRecurrence() != Recurrence.NONE) {
                next = createNextBill(bill);
                billRepository.saveAndFlush(next);
            }

            return new PayBillResponse(
                    BillResponse.from(bill),
                    next != null ? BillResponse.from(next) : null
            );

        } catch (RuntimeException e) {
            // Compensating action: undo the expense we just created
            compensate(expenseId);
            throw e;
        }
    }

    // Cancelling also stops a recurring series: no next bill is created
    @Transactional
    public BillResponse cancelBill(Long id, Long userId) {
        Bill bill = findOwnedBill(id, userId);
        requireOpen(bill, "cancelled");

        bill.changeStatus(BillStatus.CANCELLED, ChangedBy.USER, "Cancelled by user");
        return BillResponse.from(billRepository.save(bill));
    }

    // ===== State changes by the system (the daily job) =====

    @Transactional
    public int refreshStatuses() {
        LocalDate today = statusPolicy.today();
        int changed = 0;

        List<Bill> overdue = billRepository.findByStatusInAndDueDateBefore(
                List.of(BillStatus.UPCOMING, BillStatus.DUE), today);
        for (Bill bill : overdue) {
            bill.changeStatus(BillStatus.OVERDUE, ChangedBy.SYSTEM, "Due date passed");
            changed++;
        }

        List<Bill> dueSoon = billRepository.findByStatusAndDueDateLessThanEqual(
                BillStatus.UPCOMING, today.plusDays(statusPolicy.dueSoonDays()));
        for (Bill bill : dueSoon) {
            bill.changeStatus(BillStatus.DUE, ChangedBy.SYSTEM, "Due date is near");
            changed++;
        }

        log.info("Bill status refresh for {}: {} bill(s) changed", today, changed);
        return changed;
    }

    // ===== helpers =====

    private Bill createNextBill(Bill paid) {
        Bill next = new Bill();
        next.setUserId(paid.getUserId());
        next.setName(paid.getName());
        next.setAmount(paid.getAmount());
        next.setCategoryId(paid.getCategoryId());
        next.setRecurrence(paid.getRecurrence());
        next.setDueDate(paid.getRecurrence().next(paid.getDueDate()));
        next.setPreviousBill(paid);
        next.changeStatus(statusPolicy.statusFor(next.getDueDate()), ChangedBy.SYSTEM,
                "Created from bill #" + paid.getId());
        return next;
    }

    private void compensate(Long expenseId) {
        try {
            expenseClient.deleteExpense(expenseId);
            log.warn("Payment failed; compensating action deleted expense #{}", expenseId);
        } catch (RuntimeException ex) {
            // Couldn't undo it: log loudly so it can be fixed by hand
            log.error("Payment failed AND expense #{} could not be deleted. Manual fix needed.", expenseId, ex);
        }
    }

    private Bill findOwnedBill(Long id, Long userId) {
        return billRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bill not found"));
    }

    private void requireOpen(Bill bill, String action) {
        if (!bill.getStatus().isOpen()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A " + bill.getStatus() + " bill cannot be " + action);
        }
    }

    private void validateCategory(Long categoryId) {
        if (!categoryClient.categoryExists(categoryId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category ID");
        }
    }

    private void applyRequest(Bill bill, BillRequest request) {
        bill.setName(request.name().trim());
        bill.setAmount(request.amount());
        bill.setDueDate(request.dueDate());
        bill.setCategoryId(request.categoryId());
        bill.setRecurrence(request.recurrence() != null ? request.recurrence() : Recurrence.NONE);
    }
}