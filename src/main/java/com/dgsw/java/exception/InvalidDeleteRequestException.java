package com.dgsw.java.exception;

public class InvalidDeleteRequestException extends BusinessException {
    public InvalidDeleteRequestException() {
        super(ErrorCode.INVALID_USER_REQUEST);
    }

    public InvalidDeleteRequestException(String message) {
        super(ErrorCode.INVALID_USER_REQUEST, message);
    }
}
