package com.endy.leasing.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PropertyRequest(
        @NotBlank @Size(max = 30) String code,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 255) String address,
        @NotBlank @Size(max = 80) String city,
        @Min(0) @Max(100) Integer bedrooms,
        @Min(0) @Max(100) Integer bathrooms,
        @DecimalMin(value = "0", inclusive = false) @Digits(integer = 6, fraction = 2) BigDecimal areaSqm,
        @Pattern(regexp = "AVAILABLE|MAINTENANCE", message = "must be AVAILABLE or MAINTENANCE") String status,
        @NotNull Long propertyTypeId,
        @NotNull Long ownerId) {}
