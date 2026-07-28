package com.example.refundreturn.exception;

/** Thrown when a requested entity (return, refund, order, etc.) can't be found. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
