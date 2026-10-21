package com.fakebook.backend.exception;

import com.fakebook.backend.dto.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<String>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String message = "Dữ liệu đã tồn tại hoặc không hợp lệ";
        String rootMsg = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();
        
        if (rootMsg != null) {
            if (rootMsg.contains("users_username_key") || rootMsg.contains("username")) {
                message = "Tên đăng nhập này đã được sử dụng";
            } else if (rootMsg.contains("users_email_key") || rootMsg.contains("email")) {
                message = "Email này đã được sử dụng";
            } else if (rootMsg.contains("users_phone_key") || rootMsg.contains("phone")) {
                message = "Số điện thoại này đã được sử dụng";
            }
        }

        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(false)
                .message(message)
                .build();
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Dữ liệu không hợp lệ")
                .data(errors)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public ResponseEntity<ApiResponse<String>> handleBadCredentials(org.springframework.security.authentication.BadCredentialsException ex) {
        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(false)
                .message("Tên đăng nhập hoặc mật khẩu không chính xác")
                .data(null)
                .build();
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<String>> handleRuntimeException(RuntimeException ex) {
        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(false)
                .message(ex.getMessage())
                .data(null)
                .build();
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGeneralException(Exception ex) {
        // Log the actual error for developers
        ex.printStackTrace();
        
        String message = "Đã có lỗi hệ thống xảy ra. Vui lòng thử lại sau.";
        if (ex.getMessage() != null && ex.getMessage().contains("duplicate key value")) {
            if (ex.getMessage().contains("username")) message = "Tên đăng nhập đã tồn tại";
            else if (ex.getMessage().contains("email")) message = "Email đã tồn tại";
            else if (ex.getMessage().contains("phone")) message = "Số điện thoại đã tồn tại";
        }

        ApiResponse<String> response = ApiResponse.<String>builder()
                .success(false)
                .message(message)
                .data(null)
                .build();
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
