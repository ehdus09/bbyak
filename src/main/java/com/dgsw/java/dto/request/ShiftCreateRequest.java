package com.dgsw.java.dto.request;

import com.dgsw.java.domain.enums.CheckPoint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ShiftCreateRequest {
    @NotNull(message = "이동할 실의 ID를 입력해주세요.")
    @Positive(message = "이동할 실의 ID는 양수여야 합니다.")
    private Long roomId;

    @NotNull(message = "신청할 사용자의 ID를 입력해주세요.")
    @Positive(message = "신청할 사용자의 ID는 양수여야 합니다.")
    private Long userId;

    @NotBlank(message = "실이동 사유를 입력해주세요.")
    @Size(max = 255, message = "실이동 사유는 255자 이하여야 합니다.")
    private String reason;

    @NotNull(message = "교시를 선택해주세요.")
    private CheckPoint checkPoint;

    @NotNull(message = "참여 학생 목록을 전달해주세요.")
    private List<@NotNull(message = "참여 학생 ID를 입력해주세요.") @Positive(message = "참여 학생 ID는 양수여야 합니다.") Long> participantIds;
}
