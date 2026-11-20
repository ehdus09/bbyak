package com.dgsw.java.service;

import com.dgsw.java.dto.request.ShiftCreateRequest;
import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.dto.response.ShiftResponse;

import java.time.LocalDate;
import java.util.List;

public interface ShiftService {
    ShiftDetailResponse getDetail(Long id);
    List<ShiftResponse> getAllShifts();
    List<ShiftResponse> getMyShifts(Long userId);
    ShiftResponse update(Long id, ShiftUpdateRequest request);
    byte[] excelExport(LocalDate requestDate);
    void cancelApproval(Long id);
    ShiftResponse create(ShiftCreateRequest request);
    void approve(Long id, Long approverId);
    void reject(Long id, Long approverId);
    void delete(Long id, Long userId);
}
