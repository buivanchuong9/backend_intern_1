package com.example.baitap.common;

import com.example.baitap.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        String code,
        String message,
        Map<String, String> errors,
        LocalDateTime timestamp
) {
    public static ErrorResponse of(ErrorCode errorCode, Map<String, String> errors) {
        return new ErrorResponse(
                errorCode.name(),
                errorCode.getMessage(),
                errors,
                LocalDateTime.now()
        );
    }
}
