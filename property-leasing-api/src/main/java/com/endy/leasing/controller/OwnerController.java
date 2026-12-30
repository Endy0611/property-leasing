package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.OwnerRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.OwnerResponse;
import com.endy.leasing.service.OwnerService;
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
@RequestMapping("/api/v1/owners")
@RequiredArgsConstructor
@Tag(name = "Owners")
public class OwnerController {

    private static final Set<String> SORTABLE = Set.of("id", "fullName", "email", "address", "createdAt");

    private final OwnerService service;

    @Operation(summary = "List owners (search by name, email, phone or address)")
    @PreAuthorize("hasAuthority('OWNER:READ')")
    @GetMapping
    public ApiResponse<PageResponse<OwnerResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        var pageable = PageRequests.of(page, size, sort, SORTABLE, Sort.by("fullName").and(Sort.by("id")));
        return ApiResponse.ok(service.list(q, pageable));
    }

    @PreAuthorize("hasAuthority('OWNER:READ')")
    @GetMapping("/{id}")
    public ApiResponse<OwnerResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PreAuthorize("hasAuthority('OWNER:CREATE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OwnerResponse> create(@Valid @RequestBody OwnerRequest request) {
        return ApiResponse.ok("Owner created", service.create(request));
    }

    @PreAuthorize("hasAuthority('OWNER:UPDATE')")
    @PutMapping("/{id}")
    public ApiResponse<OwnerResponse> update(@PathVariable Long id, @Valid @RequestBody OwnerRequest request) {
        return ApiResponse.ok("Owner updated", service.update(id, request));
    }

    @PreAuthorize("hasAuthority('OWNER:DELETE')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Owner deleted", null);
    }
}
