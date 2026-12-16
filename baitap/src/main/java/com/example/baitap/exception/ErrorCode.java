package com.example.baitap.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
RequiredArgsConstructor
public enum ErrorCode {
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"),
    NATIONAL_ID_EXISTS(HttpStatus.CONFLICT, "Số CMND/CCCD đã tồn tại");

    private final HttpStatus status;
    private  final String message;
}
