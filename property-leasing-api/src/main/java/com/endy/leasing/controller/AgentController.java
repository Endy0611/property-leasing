package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.AgentRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PageResponse;
import com.endy.leasing.model.dto.response.AgentResponse;
import com.endy.leasing.service.AgentService;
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
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
@Tag(name = "Agents")
public class AgentController {

    private static final Set<String> SORTABLE = Set.of("id", "fullName", "email", "licenseNo", "createdAt");

    private final AgentService service;

    @Operation(summary = "List agents (search by name, email, phone or licence number)")
    @PreAuthorize("hasAuthority('AGENT:READ')")
    @GetMapping
    public ApiResponse<PageResponse<AgentResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        var pageable = PageRequests.of(page, size, sort, SORTABLE, Sort.by("fullName").and(Sort.by("id")));
        return ApiResponse.ok(service.list(q, pageable));
    }

    @PreAuthorize("hasAuthority('AGENT:READ')")
    @GetMapping("/{id}")
    public ApiResponse<AgentResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PreAuthorize("hasAuthority('AGENT:CREATE')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AgentResponse> create(@Valid @RequestBody AgentRequest request) {
        return ApiResponse.ok("Agent created", service.create(request));
    }

    @PreAuthorize("hasAuthority('AGENT:UPDATE')")
    @PutMapping("/{id}")
    public ApiResponse<AgentResponse> update(@PathVariable Long id, @Valid @RequestBody AgentRequest request) {
        return ApiResponse.ok("Agent updated", service.update(id, request));
    }

    @PreAuthorize("hasAuthority('AGENT:DELETE')")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Agent deleted", null);
    }
}
