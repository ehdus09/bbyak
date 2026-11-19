package com.dgsw.java.exception;

public class ShiftNotPendingException extends BusinessException {
    public ShiftNotPendingException() {
        super(ErrorCode.SHIFT_NOT_PENDING);
    }
}
