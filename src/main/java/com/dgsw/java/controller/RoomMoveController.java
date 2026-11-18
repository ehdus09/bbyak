package com.dgsw.java.controller;

import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.RoomMoveResponse;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.exception.BusinessException;
import com.dgsw.java.service.RoomMoveService;
import com.dgsw.java.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/room-moves")
@RequiredArgsConstructor
public class RoomMoveController {
    private final RoomMoveService roomMoveService;
    private final ShiftService shiftService;

    @GetMapping("/get-all-room-moves")
    public ResponseEntity<List<RoomMoveResponse>> getAllRoomMoves() {
        return ResponseEntity.ok(roomMoveService.getAllRoomMoves());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShiftResponse> update(@PathVariable("id") Long id, @RequestBody ShiftUpdateRequest request) {
        validateRequest(request);
        return ResponseEntity.ok(shiftService.update(id, request));
    }

    private void validateRequest(ShiftUpdateRequest request) {
        if (request.getRoomId() == null || request.getRoomId() <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "이동할 실의 올바른 ID를 입력해주세요.");
        }

        if (request.getReason() == null || request.getReason().isBlank() || request.getReason().length() > 255) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "실이동 사유는 공백이 아닌 255자 이하로 입력해주세요.");
        }

        if (request.getCheckPoint() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "교시를 선택해주세요.");
        }

        if (request.getParticipantIds() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "참여 학생 목록을 전달해주세요.");
        }

        if (request.getParticipantIds().stream().anyMatch(id -> id == null || id <= 0)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "참여 학생 ID는 양수여야 합니다.");
        }
    }
}
