package com.endy.leasing.exception;

/** Duplicate value, overlapping lease or a record that is still referenced (409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
