package com.endy.leasing.model.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** leaseNo empty = generated. agentId is ignored for AGENT users (their own agent is used). */
public record LeaseRequest(
        @Size(max = 30) String leaseNo,
        @NotNull Long propertyId,
        @NotNull Long tenantId,
        Long agentId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("9999999999.99") @Digits(integer = 10, fraction = 2) BigDecimal monthlyRent,
        @DecimalMin("0") @DecimalMax("9999999999.99") @Digits(integer = 10, fraction = 2) BigDecimal deposit) {}
