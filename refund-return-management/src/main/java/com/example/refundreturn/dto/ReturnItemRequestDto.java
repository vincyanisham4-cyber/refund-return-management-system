package com.example.refundreturn.dto;

import com.example.refundreturn.enums.ItemCondition;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** One line of a return creation request — which order item, how many, what condition. */
public record ReturnItemRequestDto(
        @NotNull Long orderItemId,
        @NotNull @Positive Integer quantity,
        @NotNull ItemCondition condition
) {
}
