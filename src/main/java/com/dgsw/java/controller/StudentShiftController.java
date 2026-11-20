package com.dgsw.java.controller;

import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/shifts")
@RequiredArgsConstructor
public class StudentShiftController {
    private final ShiftService shiftService;

    @GetMapping
    public ResponseEntity<List<ShiftResponse>> getAllShifts() {
        return ResponseEntity.ok(shiftService.getAllShifts());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShiftResponse> update(@PathVariable("id") Long id, @Valid @RequestBody ShiftUpdateRequest request) {
        return ResponseEntity.ok(shiftService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShift(@PathVariable("id") Long id, Long userId) {
        shiftService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
