package com.dgsw.java.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ShiftApprovalRequest {
    @NotNull(message = "승인자 ID를 입력해주세요.")
    @Positive(message = "승인자 ID는 양수여야 합니다.")
    private Long approverId;
}
