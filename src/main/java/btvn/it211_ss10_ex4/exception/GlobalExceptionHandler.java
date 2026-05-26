package btvn.it211_ss10_ex4.exception;

import btvn.it211_ss10_ex4.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Xử lý lỗi Nghiệp vụ (Ném ra từ Service) -> HTTP 400
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
        log.warn("Lỗi nghiệp vụ - Code: {}, Message: {}", ex.getErrorCode(), ex.getMessage());

        ErrorResponse response = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .build();
        return ResponseEntity.badRequest().body(response);
    }

    // 2. Xử lý lỗi Validation (Từ Controller) -> HTTP 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        log.warn("Lỗi dữ liệu đầu vào: {}", errorMessage);

        ErrorResponse response = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("VALIDATION_ERROR")
                .message(errorMessage)
                .build();
        return ResponseEntity.badRequest().body(response);
    }

    // 3. Xử lý lỗi Hệ thống (Các Exception chưa được lường trước) -> HTTP 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleSystemException(Exception ex) {
        // Bắt buộc in Stack Trace ra log (để Dev/Ops sửa)
        log.error("LỖI HỆ THỐNG NGHIÊM TRỌNG: {}", ex.getMessage(), ex);

        // NHƯNG Ẩn hoàn toàn Stack Trace với Client
        ErrorResponse response = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .errorCode("SYSTEM_ERROR")
                .message("Lỗi máy chủ nội bộ. Vui lòng liên hệ quản trị viên")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}