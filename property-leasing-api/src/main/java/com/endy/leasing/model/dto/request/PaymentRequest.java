package com.endy.leasing.model.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** paymentNo empty = generated. periodMonth may be any day of the month; it is stored as the first day (A-12). */
public record PaymentRequest(
        @Size(max = 30) String paymentNo,
        @NotNull Long leaseId,
        @NotNull LocalDate paymentDate,
        @NotNull LocalDate periodMonth,
        @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("9999999999.99") @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotNull @Pattern(regexp = "CASH|BANK_TRANSFER|CARD|MOBILE_PAYMENT", message = "must be CASH, BANK_TRANSFER, CARD or MOBILE_PAYMENT") String method,
        @Size(max = 255) String note) {}
