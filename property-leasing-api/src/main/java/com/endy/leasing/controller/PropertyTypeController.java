package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.PropertyTypeRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.PropertyTypeResponse;
import com.endy.leasing.service.PropertyTypeService;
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
@RequestMapping("/api/v1/property-types")
@RequiredArgsConstructor
@Tag(name = "Property types")
public class PropertyTypeController {

    private static final Set<String> SORTABLE = Set.of("id", "name", "createdAt");

    private final PropertyTypeService service;

    @Operation(summary = "List property types (search by name or description)")
    @PreAuthorize("hasAuthority('PROPERTY_TYPE:READ')")
    @GetMapping
    public ApiResponse<PageResponse<PropertyTypeResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        var pageable = PageRequests.of(page, size, sort, SORTABLE, Sort.by("name").and(Sort.by("id")));
        return ApiResponse.ok(service.list(q, pageable));
    }

    @PreAuthorize("hasAuthority('PROPERTY_TYPE:READ')")
    @GetMapping("/{id}")
    public ApiResponse<PropertyTypeResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PreAuthorize("hasAuthority('PROPERTY_TYPE:CREATE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PropertyTypeResponse> create(@Valid @RequestBody PropertyTypeRequest request) {
        return ApiResponse.ok("Property type created", service.create(request));
    }

    @PreAuthorize("hasAuthority('PROPERTY_TYPE:UPDATE')")
    @PutMapping("/{id}")
    public ApiResponse<PropertyTypeResponse> update(@PathVariable Long id, @Valid @RequestBody PropertyTypeRequest request) {
        return ApiResponse.ok("Property type updated", service.update(id, request));
    }

    @PreAuthorize("hasAuthority('PROPERTY_TYPE:DELETE')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Property type deleted", null);
    }
}
