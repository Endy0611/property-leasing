package com.endy.leasing.model.dto.response;

import java.util.List;

public record RoleResponse(Long id, String name, List<Long> permissionIds, List<String> permissions, long userCount) {}
