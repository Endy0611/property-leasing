package com.endy.leasing.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LeaseStatusRequest(
        @NotBlank @Pattern(regexp = "ACTIVE|EXPIRED|TERMINATED|CANCELLED", message = "must be ACTIVE, EXPIRED, TERMINATED or CANCELLED") String status) {}
