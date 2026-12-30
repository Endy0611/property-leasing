package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.PropertyRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PropertyResponse;
import com.endy.leasing.service.PropertyService;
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
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
@Tag(name = "Properties")
public class PropertyController {

    private static final Set<String> SORTABLE = Set.of("id", "code", "title", "city", "bedrooms", "bathrooms", "areaSqm", "status", "createdAt");

    private final PropertyService service;

    @Operation(summary = "List properties (search by code, title, address or city; filter by status, type, owner)")
    @PreAuthorize("hasAuthority('PROPERTY:READ')")
    @GetMapping
    public ApiResponse<PageResponse<PropertyResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long propertyTypeId,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        var pageable = PageRequests.of(page, size, sort, SORTABLE, Sort.by("code").and(Sort.by("id")));
        return ApiResponse.ok(service.list(q, status, propertyTypeId, ownerId, pageable));
    }

    @PreAuthorize("hasAuthority('PROPERTY:READ')")
    @GetMapping("/{id}")
    public ApiResponse<PropertyResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PreAuthorize("hasAuthority('PROPERTY:CREATE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PropertyResponse> create(@Valid @RequestBody PropertyRequest request) {
        return ApiResponse.ok("Property created", service.create(request));
    }

    @PreAuthorize("hasAuthority('PROPERTY:UPDATE')")
    @PutMapping("/{id}")
    public ApiResponse<PropertyResponse> update(@PathVariable Long id, @Valid @RequestBody PropertyRequest request) {
        return ApiResponse.ok("Property updated", service.update(id, request));
    }

    @PreAuthorize("hasAuthority('PROPERTY:DELETE')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Property deleted", null);
    }
}
