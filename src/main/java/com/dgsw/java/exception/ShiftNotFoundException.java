package com.dgsw.java.exception;

public class ShiftNotFoundException extends BusinessException {
    public ShiftNotFoundException() {
        super(ErrorCode.SHIFT_NOT_FOUND);
    }
}
