package com.site.bill_service.controller;

import com.site.bill_service.dto.*;
import com.site.bill_service.model.BillStatus;
import com.site.bill_service.repository.BillRepository;
import com.site.bill_service.service.BillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;
    private final BillRepository billRepository;

    public BillController(BillService billService, BillRepository billRepository) {
        this.billService = billService;
        this.billRepository = billRepository;
    }

    // List with pagination and an optional status filter, e.g.
    // GET /api/bills?status=OVERDUE&page=0&size=10
    @GetMapping
    public PageResponse<BillResponse> getBills(
            @RequestParam(required = false) BillStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal Jwt jwt) {
        return billService.getBills(userId(jwt), status, page, size);
    }

    // Detail page: the bill plus its full status history
    @GetMapping("/{id}")
    public BillDetailResponse getBill(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return billService.getBill(id, userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse createBill(@Valid @RequestBody BillRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return billService.createBill(request, userId(jwt));
    }

    @PutMapping("/{id}")
    public BillResponse updateBill(@PathVariable Long id,
                                   @Valid @RequestBody BillRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return billService.updateBill(id, request, userId(jwt));
    }

    // State changes are actions, so they're POSTs to their own paths
    @PostMapping("/{id}/pay")
    public PayBillResponse payBill(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return billService.payBill(id, userId(jwt));
    }

    @PostMapping("/{id}/cancel")
    public BillResponse cancelBill(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return billService.cancelBill(id, userId(jwt));
    }

    // Used by Category Service before deleting a category
    @GetMapping("/category/{categoryId}/in-use")
    public boolean isCategoryUsed(@PathVariable Long categoryId) {
        return billRepository.existsByCategoryId(categoryId);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}