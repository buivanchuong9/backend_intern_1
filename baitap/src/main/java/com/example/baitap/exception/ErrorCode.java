package com.example.baitap.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    /** lỗi chung **/
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Dữ liệu gửi lên không hợp lệ"),
    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, "Khoảng thời gian không hợp lệ, ngày bắt đầu phải trước ngày kết thúc"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy đường dẫn yêu cầu"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Phương thức HTTP không được hỗ trợ"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Định dạng dữ liệu không được hỗ trợ"),
    DATA_CONFLICT(HttpStatus.CONFLICT, "Dữ liệu bị trùng hoặc vi phạm ràng buộc"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi hệ thống"),

    /** khách hàng **/
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"),
    NATIONAL_ID_EXISTS(HttpStatus.CONFLICT, "Số CMND/CCCD đã tồn tại"),
    CUSTOMER_NOT_ACTIVE(HttpStatus.CONFLICT, "Khách hàng không ở trạng thái hoạt động"),
    CUSTOMER_HAS_ACCOUNT(HttpStatus.CONFLICT, "Khách hàng đã có tài khoản, không thể xóa khách hàng"),

    /** tài khoản **/
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"), 
    ACCOUNT_NOT_ACTIVE(HttpStatus.CONFLICT, "Tài khoản không ở trạng thái hoạt động"),
    ACCOUNT_ALREADY_CLOSED(HttpStatus.CONFLICT, "Tài khoản đã đóng, không thể thay đổi"),
    ACCOUNT_BALANCE_NOT_ZERO(HttpStatus.CONFLICT, "Chỉ được đóng tài khoản khi số dư bằng 0"),
    INVALID_STATUS_CHANGE(HttpStatus.CONFLICT, "Trạng thái mới không hợp lệ so với trạng thái hiện tại"),

    /** giao dịch **/
    TRANSACTION_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy giao dịch"),
    INSUFFICIENT_BALANCE(HttpStatus.UNPROCESSABLE_ENTITY, "Số dư không đủ để thực hiên giao dịch"),
    SAME_ACCOUNT_TRANSFER(HttpStatus.BAD_REQUEST, "Không được chuyển tiền cho chính tài khoản nguồn"),

    /** hạn mức**/
    LIMIT_PER_TRANSACTION_EXCEEDED(HttpStatus.UNPROCESSABLE_ENTITY, "Số tiền vượt quá hạn mức giao dịch"),
    LIMIT_DAILY_AMOUNT_EXCEEDED(HttpStatus.UNPROCESSABLE_ENTITY, "Số tiền vượt quá hạn mức giao dịch trong ngày"),
    LIMIT_DAILY_COUNT_EXCEEDED(HttpStatus.UNPROCESSABLE_ENTITY, "Đã hết số lần giao dịch trong ngày");

    private final HttpStatus status;
    private final String message;
}
