package com.endy.leasing.model.dto.response;

import java.time.Instant;

public record TenantResponse(
        Long id, String fullName, String email, String phone, String nationalId, Instant createdAt, Instant updatedAt) {}
