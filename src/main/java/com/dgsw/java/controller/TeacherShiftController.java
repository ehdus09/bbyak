package com.dgsw.java.controller;

import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
