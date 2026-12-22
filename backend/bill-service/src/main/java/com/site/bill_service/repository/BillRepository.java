package com.site.bill_service.repository;

import com.site.bill_service.model.Bill;
import com.site.bill_service.model.BillStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    // The list page: one page of a user's bills, optionally filtered by status
    Page<Bill> findByUserId(Long userId, Pageable pageable);

    Page<Bill> findByUserIdAndStatus(Long userId, BillStatus status, Pageable pageable);

    // One bill, only if this user owns it
    Optional<Bill> findByIdAndUserId(Long id, Long userId);

    // For the daily job: UPCOMING bills whose due date is close enough to become DUE
    List<Bill> findByStatusAndDueDateLessThanEqual(BillStatus status, LocalDate date);

    // For the daily job: open bills whose due date has passed (become OVERDUE)
    List<Bill> findByStatusInAndDueDateBefore(Collection<BillStatus> statuses, LocalDate date);

    // Used before deleting a category
    boolean existsByCategoryId(Long categoryId);
}