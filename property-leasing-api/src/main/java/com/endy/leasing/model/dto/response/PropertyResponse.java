package com.endy.leasing.model.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record PropertyResponse(
        Long id, String code, String title, String address, String city, int bedrooms, int bathrooms,
        BigDecimal areaSqm, String status, String effectiveStatus,
        Long propertyTypeId, String propertyTypeName, Long ownerId, String ownerName,
        Instant createdAt, Instant updatedAt) {}
