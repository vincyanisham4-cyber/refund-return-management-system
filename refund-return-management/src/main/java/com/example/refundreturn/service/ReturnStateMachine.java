package com.example.refundreturn.service;

import com.example.refundreturn.enums.ReturnStatus;
import com.example.refundreturn.exception.InvalidStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Encodes the return lifecycle as an explicit allow-list of transitions,
 * so "which states can move where" lives in exactly one place instead
 * of being scattered across if-statements in the service methods.
 */
@Component
public class ReturnStateMachine {

    private static final Map<ReturnStatus, Set<ReturnStatus>> ALLOWED = new EnumMap<>(ReturnStatus.class);

    static {
        ALLOWED.put(ReturnStatus.REQUESTED, EnumSet.of(ReturnStatus.UNDER_REVIEW));
        ALLOWED.put(ReturnStatus.UNDER_REVIEW, EnumSet.of(ReturnStatus.APPROVED, ReturnStatus.REJECTED));
        ALLOWED.put(ReturnStatus.APPROVED, EnumSet.of(ReturnStatus.ITEM_RECEIVED));
        ALLOWED.put(ReturnStatus.ITEM_RECEIVED, EnumSet.of(ReturnStatus.REFUND_INITIATED));
        ALLOWED.put(ReturnStatus.REFUND_INITIATED, EnumSet.of(ReturnStatus.REFUND_COMPLETED));
        ALLOWED.put(ReturnStatus.REJECTED, EnumSet.of(ReturnStatus.CLOSED));
        ALLOWED.put(ReturnStatus.REFUND_COMPLETED, EnumSet.noneOf(ReturnStatus.class));
        ALLOWED.put(ReturnStatus.CLOSED, EnumSet.noneOf(ReturnStatus.class));
    }

    /** @throws InvalidStateTransitionException if {@code to} is not reachable from {@code from}. */
    public void assertTransitionAllowed(ReturnStatus from, ReturnStatus to) {
        Set<ReturnStatus> allowedTargets = ALLOWED.getOrDefault(from, EnumSet.noneOf(ReturnStatus.class));
        if (!allowedTargets.contains(to)) {
            throw new InvalidStateTransitionException(from, to);
        }
    }
}
