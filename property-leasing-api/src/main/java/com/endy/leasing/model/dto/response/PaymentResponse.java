package com.endy.leasing.model.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        String paymentNo,
        Long leaseId,
        String leaseNo,
        String tenantName,
        String propertyTitle,
        LocalDate paymentDate,
        LocalDate periodMonth,
        BigDecimal amount,
        String method,
        String note,
        Instant createdAt,
        Instant updatedAt) {}
