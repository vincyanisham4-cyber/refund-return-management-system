package com.example.refundreturn.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Request body for POST /api/returns. */
public record CreateReturnRequestDto(
        @NotNull Long orderId,
        @NotEmpty @Valid List<ReturnItemRequestDto> items,
        @Size(max = 1000) String reason
) {
}
