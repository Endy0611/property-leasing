package com.endy.leasing.model.dto.response;

import java.time.Instant;

public record PropertyTypeResponse(Long id, String name, String description, Instant createdAt, Instant updatedAt) {}
