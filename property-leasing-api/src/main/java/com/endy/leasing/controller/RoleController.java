package com.endy.leasing.controller;

import com.endy.leasing.model.dto.request.RolePermissionsRequest;
import com.endy.leasing.model.dto.response.ApiResponse;
import com.endy.leasing.model.dto.response.PermissionResponse;
import com.endy.leasing.model.dto.response.RoleResponse;
import com.endy.leasing.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Roles and permissions")
public class RoleController {

    private final RoleService service;

    @PreAuthorize("hasAuthority('ROLE:READ')")
    @GetMapping("/roles")
    public ApiResponse<List<RoleResponse>> roles() {
        return ApiResponse.ok(service.list());
    }

    @PreAuthorize("hasAuthority('ROLE:READ')")
    @GetMapping("/roles/{id}")
    public ApiResponse<RoleResponse> role(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @Operation(summary = "Replace the permissions of a role (ADMIN is fixed)")
    @PreAuthorize("hasAuthority('ROLE:UPDATE')")
    @PutMapping("/roles/{id}/permissions")
    public ApiResponse<RoleResponse> setPermissions(@PathVariable Long id, @Valid @RequestBody RolePermissionsRequest request) {
        return ApiResponse.ok("Role permissions updated", service.setPermissions(id, request.permissionIds()));
    }

    @PreAuthorize("hasAuthority('PERMISSION:READ')")
    @GetMapping("/permissions")
    public ApiResponse<List<PermissionResponse>> permissions() {
        return ApiResponse.ok(service.permissions());
    }
}
