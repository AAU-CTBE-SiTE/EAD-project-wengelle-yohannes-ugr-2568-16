package com.site.bill_service.repository;

import com.site.bill_service.model.BillStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillStatusHistoryRepository extends JpaRepository<BillStatusHistory, Long> {
}