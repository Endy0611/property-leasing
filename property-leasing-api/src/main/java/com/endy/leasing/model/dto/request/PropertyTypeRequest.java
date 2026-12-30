package com.endy.leasing.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PropertyTypeRequest(
        @NotBlank @Size(max = 80) String name,
        @Size(max = 255) String description) {}
