package com.dgsw.java.dto.response;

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
}
