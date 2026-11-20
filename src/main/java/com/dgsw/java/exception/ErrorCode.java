package com.dgsw.java.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    SHIFT_NOT_FOUND(HttpStatus.NOT_FOUND, "실이동 신청을 찾을 수 없습니다."),
    SHIFT_NOT_APPROVED(HttpStatus.CONFLICT, "승인된 실이동 신청만 승인 취소할 수 있습니다."),
    SHIFT_NOT_PENDING(HttpStatus.CONFLICT, "승인 대기 중인 실이동 신청만 처리할 수 있습니다."),
    ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "이동할 실을 찾을 수 없습니다."),
    ROOM_IN_USE(HttpStatus.CONFLICT, "현재 사용 중인 실로는 이동을 신청하거나 수정할 수 없습니다."),
    INVALID_USER_REQUEST(HttpStatus.FORBIDDEN, "실이동 신청자만 신청을 취소할 수 있습니다."),
    STUDENT_NOT_FOUND(HttpStatus.NOT_FOUND, "참여 명단에 존재하지 않는 학생이 포함되어 있습니다."),
    PARTICIPANT_NOT_STUDENT(HttpStatus.BAD_REQUEST, "참여 명단에는 학생만 포함할 수 있습니다."),
    APPROVAL_DATA_INCONSISTENT(HttpStatus.INTERNAL_SERVER_ERROR, "승인 정보를 확인할 수 없습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),
    APPROVER_NOT_FOUND(HttpStatus.NOT_FOUND, "승인자를 찾을 수 없습니다."),
    APPROVER_NOT_TEACHER(HttpStatus.BAD_REQUEST, "선생님만 실이동 신청을 승인하거나 거절할 수 있습니다.");

    private final HttpStatus status;
    private final String message;
}
