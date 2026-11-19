package com.dgsw.java.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ErrorResponse {
    private final String code;
    private final String message;
    private final List<FieldErrorResponse> errors;

    public static ErrorResponse of(String code, String message, List<FieldErrorResponse> errors) {
        return ErrorResponse.builder().code(code).message(message).errors(errors).build();
    }
}
