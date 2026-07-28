package com.example.refundreturn.exception;

/** Thrown when a return is requested after the configured return window has elapsed. */
public class ReturnWindowExpiredException extends RuntimeException {
    public ReturnWindowExpiredException(String message) {
        super(message);
    }
}
