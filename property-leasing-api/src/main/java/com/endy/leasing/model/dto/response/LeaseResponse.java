package com.endy.leasing.model.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record LeaseResponse(
        Long id, String leaseNo, Long propertyId, String propertyCode, String propertyTitle,
        Long tenantId, String tenantName, Long agentId, String agentName,
        LocalDate startDate, LocalDate endDate, BigDecimal monthlyRent, BigDecimal deposit,
        String status, BigDecimal paidTotal, Instant createdAt, Instant updatedAt) {}
