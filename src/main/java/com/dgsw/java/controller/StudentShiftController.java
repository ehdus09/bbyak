package com.dgsw.java.controller;

import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.exception.InvalidInputException;
import com.dgsw.java.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/shifts")
@RequiredArgsConstructor
public class StudentShiftController {
    private final ShiftService shiftService;

    @GetMapping("/{id}")
    public ResponseEntity<List<ShiftResponse>> getMyShifts(@PathVariable("id") Long userId) {
        List<ShiftResponse> myShifts = shiftService.getMyShifts(userId);
        return ResponseEntity.ok(myShifts);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShiftResponse> update(@PathVariable("id") Long id, @RequestBody ShiftUpdateRequest request) {
        validateRequest(request);
        return ResponseEntity.ok(shiftService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShift(@PathVariable("id") Long id, Long userId) {
        shiftService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }


    private void validateRequest(ShiftUpdateRequest request) {
        if (request.getRoomId() == null || request.getRoomId() <= 0) {
            throw new InvalidInputException("이동할 실의 올바른 ID를 입력해주세요.");
        }

        if (request.getReason() == null || request.getReason().isBlank() || request.getReason().length() > 255) {
            throw new InvalidInputException("실이동 사유는 공백이 아닌 255자 이하로 입력해주세요.");
        }

        if (request.getCheckPoint() == null) {
            throw new InvalidInputException("교시를 선택해주세요.");
        }

        if (request.getParticipantIds() == null) {
            throw new InvalidInputException("참여 학생 목록을 전달해주세요.");
        }

        if (request.getParticipantIds().stream().anyMatch(id -> id == null || id <= 0)) {
            throw new InvalidInputException("참여 학생 ID는 양수여야 합니다.");
        }
    }
}
