package com.paymentplatform.payment.config;

import com.paymentplatform.common.dto.ApiResponse;
import com.paymentplatform.common.exception.PaymentPlatformException;
import com.paymentplatform.common.exception.PaymentValidationException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * Handle PaymentValidationException
     */
    @ExceptionHandler(PaymentValidationException.class)
    public ResponseEntity<ApiResponse<?>> handlePaymentValidationException(
            PaymentValidationException ex,
            HttpServletRequest request
    ) {
        log.warn("Validation error: {} [ErrorCode: {}]", ex.getMessage(), ex.getErrorCode());
        
        ApiResponse<?> response = ApiResponse.error(
                ex.getMessage(),
                ex.getErrorCode(),
                getTraceId(request)
        );
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
    
    /**
     * Handle PaymentPlatformException
     */
    @ExceptionHandler(PaymentPlatformException.class)
    public ResponseEntity<ApiResponse<?>> handlePaymentPlatformException(
            PaymentPlatformException ex,
            HttpServletRequest request
    ) {
        log.error("Platform error: {} [ErrorCode: {}]", ex.getMessage(), ex.getErrorCode(), ex);
        
        ApiResponse<?> response = ApiResponse.error(
                ex.getMessage(),
                ex.getErrorCode(),
                getTraceId(request)
        );
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
    
    /**
     * Handle MethodArgumentNotValidException (validation errors)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        
        log.warn("Validation error: {}", message);
        
        ApiResponse<?> response = ApiResponse.error(
                "Validation failed: " + message,
                "VALIDATION_ERROR",
                getTraceId(request)
        );
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
    
    /**
     * Handle generic exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unexpected error: ", ex);
        
        ApiResponse<?> response = ApiResponse.error(
                "An unexpected error occurred",
                "INTERNAL_SERVER_ERROR",
                getTraceId(request)
        );
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
    
    /**
     * Extract trace ID from request
     */
    private String getTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        return (traceId != null && !traceId.isEmpty()) ? traceId : "N/A";
    }
}
