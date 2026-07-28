package com.example.refundreturn.service;

import com.example.refundreturn.dto.RefundResponseDto;

public interface RefundService {

    RefundResponseDto getRefund(Long id);

    /** Marks a PROCESSING refund as COMPLETED. In a real system this would be called by a payment-gateway webhook. */
    RefundResponseDto markCompleted(Long refundId, String gatewayResponse, boolean success);
}
