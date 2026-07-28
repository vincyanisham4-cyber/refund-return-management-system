package com.example.refundreturn.exception;

import java.time.LocalDateTime;

/** Uniform error payload returned by the GlobalExceptionHandler. */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
