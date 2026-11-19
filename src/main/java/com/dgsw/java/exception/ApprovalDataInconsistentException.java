package com.dgsw.java.exception;

public class ApprovalDataInconsistentException extends BusinessException {
    public ApprovalDataInconsistentException() {
        super(ErrorCode.APPROVAL_DATA_INCONSISTENT);
    }
}
