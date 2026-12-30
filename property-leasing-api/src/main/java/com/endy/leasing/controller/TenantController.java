package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.TenantRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.TenantResponse;
import com.endy.leasing.service.TenantService;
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
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenants")
public class TenantController {

    private static final Set<String> SORTABLE = Set.of("id", "fullName", "email", "nationalId", "createdAt");

    private final TenantService service;

    @Operation(summary = "List tenants (search by name, email, phone or national id)")
    @PreAuthorize("hasAuthority('TENANT:READ')")
    @GetMapping
    public ApiResponse<PageResponse<TenantResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        var pageable = PageRequests.of(page, size, sort, SORTABLE, Sort.by("fullName").and(Sort.by("id")));
        return ApiResponse.ok(service.list(q, pageable));
    }

    @PreAuthorize("hasAuthority('TENANT:READ')")
    @GetMapping("/{id}")
    public ApiResponse<TenantResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PreAuthorize("hasAuthority('TENANT:CREATE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TenantResponse> create(@Valid @RequestBody TenantRequest request) {
        return ApiResponse.ok("Tenant created", service.create(request));
    }

    @PreAuthorize("hasAuthority('TENANT:UPDATE')")
    @PutMapping("/{id}")
    public ApiResponse<TenantResponse> update(@PathVariable Long id, @Valid @RequestBody TenantRequest request) {
        return ApiResponse.ok("Tenant updated", service.update(id, request));
    }

    @PreAuthorize("hasAuthority('TENANT:DELETE')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Tenant deleted", null);
    }
}
