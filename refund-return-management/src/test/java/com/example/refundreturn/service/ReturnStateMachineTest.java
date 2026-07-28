package com.example.refundreturn.service;

import com.example.refundreturn.enums.ReturnStatus;
import com.example.refundreturn.exception.InvalidStateTransitionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReturnStateMachineTest {

    private final ReturnStateMachine stateMachine = new ReturnStateMachine();

    @Test
    void allowsEachStepOfTheHappyPath() {
        assertDoesNotThrow(() -> stateMachine.assertTransitionAllowed(ReturnStatus.REQUESTED, ReturnStatus.UNDER_REVIEW));
        assertDoesNotThrow(() -> stateMachine.assertTransitionAllowed(ReturnStatus.UNDER_REVIEW, ReturnStatus.APPROVED));
        assertDoesNotThrow(() -> stateMachine.assertTransitionAllowed(ReturnStatus.APPROVED, ReturnStatus.ITEM_RECEIVED));
        assertDoesNotThrow(() -> stateMachine.assertTransitionAllowed(ReturnStatus.ITEM_RECEIVED, ReturnStatus.REFUND_INITIATED));
        assertDoesNotThrow(() -> stateMachine.assertTransitionAllowed(ReturnStatus.REFUND_INITIATED, ReturnStatus.REFUND_COMPLETED));
    }

    @Test
    void allowsRejectionPath() {
        assertDoesNotThrow(() -> stateMachine.assertTransitionAllowed(ReturnStatus.UNDER_REVIEW, ReturnStatus.REJECTED));
        assertDoesNotThrow(() -> stateMachine.assertTransitionAllowed(ReturnStatus.REJECTED, ReturnStatus.CLOSED));
    }

    @Test
    void rejectsSkippingStates() {
        // Can't jump straight from REQUESTED to APPROVED, skipping UNDER_REVIEW.
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.assertTransitionAllowed(ReturnStatus.REQUESTED, ReturnStatus.APPROVED));
    }

    @Test
    void rejectsTransitionsOutOfTerminalStates() {
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.assertTransitionAllowed(ReturnStatus.REFUND_COMPLETED, ReturnStatus.REQUESTED));
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.assertTransitionAllowed(ReturnStatus.CLOSED, ReturnStatus.UNDER_REVIEW));
    }

    @Test
    void rejectsReReviewingAnApprovedReturn() {
        assertThrows(InvalidStateTransitionException.class,
                () -> stateMachine.assertTransitionAllowed(ReturnStatus.APPROVED, ReturnStatus.REJECTED));
    }
}
