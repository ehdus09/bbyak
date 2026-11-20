package com.dgsw.java.exception;

public class ShiftNotApprovedException extends BusinessException {
    public ShiftNotApprovedException() {
        super(ErrorCode.SHIFT_NOT_APPROVED);
    }
}
