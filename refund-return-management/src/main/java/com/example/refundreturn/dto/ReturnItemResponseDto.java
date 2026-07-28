package com.example.refundreturn.dto;

import com.example.refundreturn.enums.ItemCondition;

import java.math.BigDecimal;

public record ReturnItemResponseDto(
        Long id,
        Long orderItemId,
        String productName,
        Integer quantity,
        ItemCondition condition,
        BigDecimal unitPrice
) {
}
