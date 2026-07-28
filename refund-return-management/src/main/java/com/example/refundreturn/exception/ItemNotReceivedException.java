package com.example.refundreturn.exception;

/** Thrown when a refund is initiated before the returned item has been marked received (and it wasn't exempt). */
public class ItemNotReceivedException extends RuntimeException {
    public ItemNotReceivedException(String message) {
        super(message);
    }
}
