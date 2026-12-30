package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.PaymentRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PaymentResponse;
import com.endy.leasing.service.PaymentService;
import com.endy.leasing.utils.PageRequests;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments")
public class PaymentController {

    private static final Set<String> SORTABLE = Set.of("id", "paymentNo", "paymentDate", "periodMonth", "amount", "method", "createdAt");

    private final PaymentService service;

    @Operation(summary = "List payments (search by payment number, lease number or tenant; filter by method and lease). AGENT users only see payments of their own leases.")
    @PreAuthorize("hasAuthority('PAYMENT:READ')")
    @GetMapping
    public ApiResponse<PageResponse<PaymentResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) Long leaseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        var pageable = PageRequests.of(page, size, sort, SORTABLE, Sort.by("paymentDate").descending().and(Sort.by("id").descending()));
        return ApiResponse.ok(service.list(q, method, leaseId, pageable));
    }

    @PreAuthorize("hasAuthority('PAYMENT:READ')")
    @GetMapping("/{id}")
    public ApiResponse<PaymentResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PreAuthorize("hasAuthority('PAYMENT:CREATE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PaymentResponse> create(@Valid @RequestBody PaymentRequest request) {
        return ApiResponse.ok("Payment created", service.create(request));
    }

    @PreAuthorize("hasAuthority('PAYMENT:UPDATE')")
    @PutMapping("/{id}")
    public ApiResponse<PaymentResponse> update(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        return ApiResponse.ok("Payment updated", service.update(id, request));
    }

    @PreAuthorize("hasAuthority('PAYMENT:DELETE')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Payment deleted", null);
    }
}
