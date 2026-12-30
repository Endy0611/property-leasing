package com.endy.leasing.model.dto.response;

import java.time.Instant;
import java.util.List;

/** Never contains the password hash. */
public record UserResponse(
        Long id,
        String email,
        String fullName,
        boolean enabled,
        Long agentId,
        String agentName,
        List<Long> roleIds,
        List<String> roles,
        Instant createdAt,
        Instant updatedAt) {}
