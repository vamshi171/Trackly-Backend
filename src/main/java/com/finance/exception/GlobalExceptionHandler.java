package com.finance.exception;

import com.finance.dto.ApiResponse;
import java.util.HashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ✅ Validation Errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .timestamp(java.time.LocalDateTime.now())
                .data(errors)
                .build();
    }

    // ✅ Duplicate Entry Error
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<String> handleDuplicateEntry(DataIntegrityViolationException ex) {
        String message = "Username or email already registered";
        
        if (ex.getMessage().contains("username")) {
            message = "Username already taken";
        } else if (ex.getMessage().contains("email")) {
            message = "Email already registered";
        }

        return ApiResponse.<String>builder()
                .success(false)
                .message(message)
                .data(null)
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    // ✅ Resource Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<String> handleNotFound(ResourceNotFoundException ex) {

        return ApiResponse.<String>builder()
                .success(false)
                .message(ex.getMessage())
                .data(null)
                .build();
    }

    // ✅ Runtime Exception
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<String> handleRuntimeException(RuntimeException ex) {

        return ApiResponse.<String>builder()
                .success(false)
                .message(ex.getMessage())
                .data(null)
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    // ✅ Generic Exception
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<String> handleGeneric(Exception ex) {

        return ApiResponse.<String>builder()
                .success(false)
                .message("Internal server error: " + ex.getMessage())
                .data(null)
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }
}