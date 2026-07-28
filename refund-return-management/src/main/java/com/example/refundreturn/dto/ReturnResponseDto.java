package com.example.refundreturn.dto;

import com.example.refundreturn.enums.ReturnStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ReturnResponseDto(
        Long id,
        Long orderId,
        Long customerId,
        List<ReturnItemResponseDto> items,
        String reason,
        String rejectionReason,
        ReturnStatus status,
        LocalDateTime requestedDate,
        LocalDateTime resolvedDate,
        RefundResponseDto refund
) {
}
