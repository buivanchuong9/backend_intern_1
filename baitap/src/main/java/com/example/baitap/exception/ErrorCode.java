package com.example.baitap.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, " Dữ liệu gửi lên không hợp lệ"),
    NATIONAL_ID_EXISTS(HttpStatus.CONFLICT, "Số CMND/CCCD đã tồn tại"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống");

    private final HttpStatus status;
    private  final String message;
}
