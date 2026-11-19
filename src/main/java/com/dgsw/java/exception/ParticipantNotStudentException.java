package com.dgsw.java.exception;

public class ParticipantNotStudentException extends BusinessException {
    public ParticipantNotStudentException() {
        super(ErrorCode.PARTICIPANT_NOT_STUDENT);
    }
}
