package com.dgsw.java.dto.response;

import com.dgsw.java.domain.Approval;
import com.dgsw.java.domain.Shift;
import com.dgsw.java.domain.enums.CheckPoint;
import com.dgsw.java.domain.enums.ShiftStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ShiftDetailResponse {
    private Long id;
    private StudentResponse applicant;
    private Long roomId;
    private String roomName;
    private String reason;
    private CheckPoint checkPoint;
    private ShiftStatus status;
    private List<StudentResponse> participants;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long approverId;
    private String approverName;
    private LocalDateTime approvedAt;

    public static ShiftDetailResponse from(Shift shift, Approval approval) {
        ShiftDetailResponseBuilder response = ShiftDetailResponse.builder()
                .id(shift.getId())
                .applicant(StudentResponse.from(shift.getUser()))
                .roomId(shift.getRoom().getId())
                .roomName(shift.getRoom().getName())
                .reason(shift.getReason())
                .checkPoint(shift.getCheckPoint())
                .status(shift.getStatus())
                .participants(StudentResponse.fromParticipants(shift.getParticipants()))
                .createdAt(shift.getCreatedAt())
                .updatedAt(shift.getUpdatedAt());

        if (approval != null) {
            response.approverId(approval.getApprover().getId())
                    .approverName(approval.getApprover().getName())
                    .approvedAt(approval.getCreatedAt());
        }

        return response.build();
    }
}
