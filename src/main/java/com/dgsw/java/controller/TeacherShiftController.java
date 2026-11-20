package com.dgsw.java.controller;

import com.dgsw.java.dto.request.ShiftApprovalRequest;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/teacher/shifts")
@RequiredArgsConstructor
public class TeacherShiftController {
    private static final MediaType XLSX = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ShiftService shiftService;

    @GetMapping("/{id}")
    public ResponseEntity<ShiftDetailResponse> getDetail(@PathVariable("id") Long id) {
        return ResponseEntity.ok(shiftService.getDetail(id));
    }

    @GetMapping
    public ResponseEntity<List<ShiftResponse>> getAllShifts() {
        return ResponseEntity.ok(shiftService.getAllShifts());
    }

    @GetMapping("/excel-export")
    public ResponseEntity<byte[]> export(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        String filename = "실이동-기록-" + date + ".xlsx";
        ContentDisposition attachment = ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(XLSX)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, attachment.toString())
                .body(shiftService.excelExport(date));
    }

    @DeleteMapping("/{id}/approval")
    public ResponseEntity<Void> cancelApproval(@PathVariable("id") Long id) {
        shiftService.cancelApproval(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approval")
    public ResponseEntity<Void> approve(
            @PathVariable("id") Long id,
            @Valid @RequestBody ShiftApprovalRequest request
    ) {
        shiftService.approve(id, request.getApproverId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/rejection")
    public ResponseEntity<Void> reject(
            @PathVariable("id") Long id,
            @Valid @RequestBody ShiftApprovalRequest request
    ) {
        shiftService.reject(id, request.getApproverId());
        return ResponseEntity.noContent().build();
    }
}
