package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.LeaseRequest;
import com.endy.leasing.model.dto.request.LeaseStatusRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.LeaseResponse;
import com.endy.leasing.service.LeaseService;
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
@RequestMapping("/api/v1/leases")
@RequiredArgsConstructor
@Tag(name = "Leases")
public class LeaseController {

    private static final Set<String> SORTABLE = Set.of("id", "leaseNo", "startDate", "endDate", "monthlyRent", "status", "createdAt");

    private final LeaseService service;

    @Operation(summary = "List leases (search by number, property, tenant or agent; filter by status, property, tenant, agent). AGENT users only see their own.")
    @PreAuthorize("hasAuthority('LEASE:READ')")
    @GetMapping
    public ApiResponse<PageResponse<LeaseResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) Long agentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        var pageable = PageRequests.of(page, size, sort, SORTABLE, Sort.by("startDate").descending().and(Sort.by("id").descending()));
        return ApiResponse.ok(service.list(q, status, propertyId, tenantId, agentId, pageable));
    }

    @PreAuthorize("hasAuthority('LEASE:READ')")
    @GetMapping("/{id}")
    public ApiResponse<LeaseResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PreAuthorize("hasAuthority('LEASE:CREATE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<LeaseResponse> create(@Valid @RequestBody LeaseRequest request) {
        return ApiResponse.ok("Lease created", service.create(request));
    }

    @PreAuthorize("hasAuthority('LEASE:UPDATE')")
    @PutMapping("/{id}")
    public ApiResponse<LeaseResponse> update(@PathVariable Long id, @Valid @RequestBody LeaseRequest request) {
        return ApiResponse.ok("Lease updated", service.update(id, request));
    }

    @PreAuthorize("hasAuthority('LEASE:DELETE')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Lease deleted", null);
    }

    @Operation(summary = "Move a lease through its life cycle: DRAFT to ACTIVE or CANCELLED, ACTIVE to EXPIRED or TERMINATED")
    @PreAuthorize("hasAuthority('LEASE:UPDATE')")
    @PostMapping("/{id}/status")
    public ApiResponse<LeaseResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody LeaseStatusRequest request) {
        return ApiResponse.ok("Lease status changed", service.changeStatus(id, request.status()));
    }
}
