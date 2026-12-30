package com.endy.leasing.exception;

/** A business rule is broken, for example a wrong lease status move (422). */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
