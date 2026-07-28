package com.example.refundreturn.dto;

import com.example.refundreturn.enums.RefundMethod;
import jakarta.validation.constraints.NotNull;

/** Request body for POST /api/returns/{id}/refund. */
public record InitiateRefundDto(
        @NotNull RefundMethod method
) {
}
