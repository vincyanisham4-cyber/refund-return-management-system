package com.example.refundreturn.dto;

import com.example.refundreturn.enums.RefundMethod;
import com.example.refundreturn.enums.RefundStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundResponseDto(
        Long id,
        Long returnRequestId,
        BigDecimal amount,
        BigDecimal restockingFee,
        RefundMethod method,
        RefundStatus status,
        LocalDateTime processedDate
) {
}
