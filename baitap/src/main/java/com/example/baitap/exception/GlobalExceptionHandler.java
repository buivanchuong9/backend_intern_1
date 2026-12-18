package com.example.baitap.exception;
import org.springframework.http.converter.HttpMessageNotReadableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import com.example.baitap.common.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice  /** xử lý ngoại lệ cho API sẽ gom hết lỗi của @RestController ném về đây **/
public class GlobalExceptionHandler {
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) { /**  bắt lỗi định dạng JSON**/
        return build(ErrorCode.INVALID_REQUEST, null);
    }
    private ResponseEntity<ErrorResponse> build(ErrorCode errorCode, Map<String, String> errors) { /** đóng gói JSON trả về **/
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode, errors));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) { /** bắt lỗi validate dữ liệu gửi lên **/
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        return build(ErrorCode.INVALID_REQUEST, errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnknown(Exception ex) { /** bắt tất cả các lỗi khác **/
        log.error("Ngoại lệ chưa được xử lý", ex);
        return build(ErrorCode.INTERNAL_ERROR, null);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) { /** bắt lỗi nghiệp vụ **/
        log.warn("Lỗi nghiệp vụ: {}", ex.getMessage());
        return build(ex.getErrorCode(), null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTyppeMismatch(MethodArgumentTypeMismatchException ex) { /** bắt lỗi sai kiểu dữ liệu gửi lên **/
        return build(ErrorCode.INVALID_REQUEST, Map.of(ex.getName(), "Giá trị không hợp lệ"));

    }

}
