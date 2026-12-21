package com.example.baitap.exception;

import com.example.baitap.common.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice  /** xử lý ngoại lệ cho API sẽ gom hết lỗi của @RestController ném về đây **/
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponse> build(ErrorCode errorCode, Map<String, String> errors) { /** đóng gói JSON trả về **/
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode, errors));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) { /** bắt lỗi nghiệp vụ **/
        log.warn("Lỗi nghiệp vụ: {}", ex.getMessage()); 
        return build(ex.getErrorCode(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) { /** bắt lỗi validate dữ liệu gửi lên **/
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(),e.getDefaultMessage()));
        return build(ErrorCode.INVALID_REQUEST, errors);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) { /**  bắt lỗi định dạng JSON**/ 
        return build(ErrorCode.INVALID_REQUEST, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) { /** bắt lỗi sai kiểu dữ liệu gửi lên **/
        return build(ErrorCode.INVALID_REQUEST,Map.of(ex.getName(), "Giá trị không hợp lệ"));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex) { /** thiếu query param bắt buộc **/
        return build(ErrorCode.INVALID_REQUEST, Map.of(ex.getParameterName(), "Thiếu tham số bắt buộc"));
    }
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handleBadSort(PropertyReferenceException ex) { /** sort theo field không tồn tại **/
        return build(ErrorCode.INVALID_REQUEST, Map.of("sort", "Không sắp xếp được theo trường: " + ex.getPropertyName()));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return build(ErrorCode.METHOD_NOT_ALLOWED, null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return build(ErrorCode.UNSUPPORTED_MEDIA_TYPE, null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex) { /** gọi sai đường dẫn **/
        return build(ErrorCode.RESOURCE_NOT_FOUND, null);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) { /** 2 request cùng lúc làm trùng unique **/
        log.warn("Vi phạm ràng buộc dữ liệu: {}", ex.getMostSpecificCause().getMessage());
        return build(ErrorCode.DATA_CONFLICT, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnknown(Exception ex) { /** bắt tất cả các lỗi khác **/
        log.error("Ngoại lệ chưa được xử lý", ex);
        return build(ErrorCode.INTERNAL_ERROR, null);
    }
}
