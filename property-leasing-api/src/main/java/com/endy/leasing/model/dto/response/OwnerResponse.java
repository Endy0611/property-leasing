package com.endy.leasing.model.dto.response;

import java.time.Instant;

public record OwnerResponse(
        Long id, String fullName, String email, String phone, String address, Instant createdAt, Instant updatedAt) {}
