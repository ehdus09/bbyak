package com.dgsw.java.exception;

public class ApproverNotTeacherException extends BusinessException {
    public ApproverNotTeacherException() {
        super(ErrorCode.APPROVER_NOT_TEACHER);
    }
}
