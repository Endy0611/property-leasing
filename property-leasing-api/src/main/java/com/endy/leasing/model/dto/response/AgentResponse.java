package com.endy.leasing.model.dto.response;

import java.time.Instant;

public record AgentResponse(
        Long id, String fullName, String email, String phone, String licenseNo, Instant createdAt, Instant updatedAt) {}
