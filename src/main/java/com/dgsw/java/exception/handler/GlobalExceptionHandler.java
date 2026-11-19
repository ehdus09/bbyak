package com.dgsw.java.exception.handler;

import com.dgsw.java.dto.response.ErrorResponse;
import com.dgsw.java.dto.response.FieldErrorResponse;
import com.dgsw.java.exception.BusinessException;
import com.dgsw.java.exception.ErrorCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException exception) {
        return toResponse(exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {
        List<FieldErrorResponse> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorResponse(error.getField(), error.getDefaultMessage()))
                .toList();
        return toResponse(ErrorCode.INVALID_INPUT, ErrorCode.INVALID_INPUT.getMessage(), errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> handleInvalidRequest(Exception exception) {
        return toResponse(ErrorCode.INVALID_INPUT, "요청 형식이나 입력값이 올바르지 않습니다.", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception) {
        if (exception instanceof org.springframework.web.ErrorResponse error) {
            String message = error.getStatusCode().is5xxServerError() ? ErrorCode.INTERNAL_SERVER_ERROR.getMessage() : "요청을 처리할 수 없습니다.";
            ErrorResponse response = ErrorResponse.of("HTTP_" + error.getStatusCode().value(), message, List.of());
            return ResponseEntity.status(error.getStatusCode()).headers(error.getHeaders()).body(response);
        }

        return toResponse(ErrorCode.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_SERVER_ERROR.getMessage(), List.of());
    }

    private ResponseEntity<ErrorResponse> toResponse(ErrorCode errorCode, String message, List<FieldErrorResponse> errors) {
        return ResponseEntity.status(errorCode.getStatus()).body(ErrorResponse.of(errorCode.name(), message, errors));
    }
}
