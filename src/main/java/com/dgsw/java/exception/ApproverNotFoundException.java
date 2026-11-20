package com.dgsw.java.exception;

public class ApproverNotFoundException extends BusinessException {
    public ApproverNotFoundException() {
        super(ErrorCode.APPROVER_NOT_FOUND);
    }
}
