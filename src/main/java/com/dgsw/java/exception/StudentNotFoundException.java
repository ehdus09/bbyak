package com.dgsw.java.exception;

public class StudentNotFoundException extends BusinessException {
    public StudentNotFoundException() {
        super(ErrorCode.STUDENT_NOT_FOUND);
    }
}
