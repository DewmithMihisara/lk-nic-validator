package com.github.dewmithmihisara.lknicvalidator;

/**
 * Thrown when a NIC string is syntactically invalid or encodes an impossible calendar date.
 */
public class NicValidationException extends RuntimeException {

    public NicValidationException(String message) {
        super(message);
    }

    public NicValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
