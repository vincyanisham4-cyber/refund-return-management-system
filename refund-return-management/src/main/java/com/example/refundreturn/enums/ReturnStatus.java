package com.example.refundreturn.enums;

/**
 * Lifecycle states for a {@code ReturnRequest}.
 *
 * Valid transitions (enforced in the service layer):
 *   REQUESTED        -> UNDER_REVIEW
 *   UNDER_REVIEW      -> APPROVED, REJECTED
 *   APPROVED          -> ITEM_RECEIVED
 *   ITEM_RECEIVED     -> REFUND_INITIATED
 *   REFUND_INITIATED  -> REFUND_COMPLETED
 *   REJECTED          -> CLOSED
 */
public enum ReturnStatus {
    REQUESTED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    ITEM_RECEIVED,
    REFUND_INITIATED,
    REFUND_COMPLETED,
    CLOSED
}
