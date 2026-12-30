package com.endy.leasing.model.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record RolePermissionsRequest(@NotNull Set<Long> permissionIds) {}
