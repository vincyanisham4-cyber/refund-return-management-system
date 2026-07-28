package com.example.refundreturn.exception;

/** Thrown when an order item already has an active (non-closed/rejected) return request. */
public class DuplicateReturnRequestException extends RuntimeException {
    public DuplicateReturnRequestException(String message) {
        super(message);
    }
}
