package com.example.refundreturn.exception;

import com.example.refundreturn.enums.ReturnStatus;

/** Thrown when an action would move a ReturnRequest to a status not reachable from its current one. */
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(ReturnStatus from, ReturnStatus to) {
        super(String.format("Cannot transition return request from %s to %s", from, to));
    }
}
