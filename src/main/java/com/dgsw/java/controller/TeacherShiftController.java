package com.dgsw.java.controller;

import com.dgsw.java.dto.request.ShiftApprovalRequest;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher/shifts")
@RequiredArgsConstructor
public class TeacherShiftController {
    private final ShiftService shiftService;

    @GetMapping("/{id}")
    public ResponseEntity<ShiftDetailResponse> getDetail(@PathVariable("id") Long id) {
        return ResponseEntity.ok(shiftService.getDetail(id));
    }

    @DeleteMapping("/{id}/approval")
    public ResponseEntity<Void> cancelApproval(@PathVariable("id") Long id) {
        shiftService.cancelApproval(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approval")
    public ResponseEntity<Void> approve(
            @PathVariable("id") Long id,
            @RequestBody ShiftApprovalRequest request
    ) {
        shiftService.approve(id, request.getApproverId());
        return ResponseEntity.noContent().build();
    }
}
