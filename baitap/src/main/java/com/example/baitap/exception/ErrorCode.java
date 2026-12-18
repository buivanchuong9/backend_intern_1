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
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống"),
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"),
    CUSTOMER_NOT_ACTIVE(HttpStatus.CONFLICT, "Khách hàng không ở trạng thái hoạt động"),
    ACCOUNT_ALREADY_CLOSED(HttpStatus.CONFLICT, "Tài khoản đã đóng, không thể thay đổi"),
    ACCOUNT_BALANCE_NOT_ZERO(HttpStatus.CONFLICT, "Chỉ được đóng tài khoản khi số dư bằng 0"),
    INVALID_STATUS_CHANGE(HttpStatus.CONFLICT, "Trạng thái mới không hợp lệ so với trạng thái hiện tại"),
    CUSTOMER_HAS_ACCOUNT(HttpStatus.CONFLICT, "Khách hàng đã có tài khoản, không thể xóa khách hàng");

    private final HttpStatus status;
    private  final String message;
}
