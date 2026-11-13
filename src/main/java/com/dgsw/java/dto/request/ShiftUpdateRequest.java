package com.dgsw.java.dto.request;

import com.dgsw.java.domain.enums.CheckPoint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ShiftUpdateRequest {
    private Long roomId;
    private String reason;
    private CheckPoint checkPoint;
    private List<Long> participantIds;
}
