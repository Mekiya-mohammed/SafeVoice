package com.safevoice.exception;

/**
 * Thrown when report input validation fails.
 */
public class InvalidReportException extends Exception {

    public InvalidReportException(String message) {
        super(message);
    }
}
