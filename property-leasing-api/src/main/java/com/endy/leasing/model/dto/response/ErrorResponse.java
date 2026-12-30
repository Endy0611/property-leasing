package com.endy.leasing.model.dto.response;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(boolean success, int code, String message, List<FieldError> fieldErrors, Instant timestamp) {

    public record FieldError(String field, String message) {}

    public static ErrorResponse of(int code, String message) {
        return new ErrorResponse(false, code, message, List.of(), Instant.now());
    }

    public static ErrorResponse of(int code, String message, List<FieldError> fieldErrors) {
        return new ErrorResponse(false, code, message, fieldErrors, Instant.now());
    }
}
