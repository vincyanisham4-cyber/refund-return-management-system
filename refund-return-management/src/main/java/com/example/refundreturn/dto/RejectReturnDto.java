package com.example.refundreturn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request body for PATCH /api/returns/{id}/reject. */
public record RejectReturnDto(
        @NotBlank @Size(max = 1000) String rejectionReason
) {
}
