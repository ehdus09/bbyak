package com.dgsw.java.service;

import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.dto.response.ShiftResponse;

import java.time.LocalDate;
import java.util.List;

public interface ShiftService {
    ShiftDetailResponse getDetail(Long id);
    List<ShiftResponse> getAllShifts();
    ShiftResponse update(Long id, ShiftUpdateRequest request);
    void delete(Long id);
    byte[] excelExport(LocalDate requestDate);
    void cancelApproval(Long id);

    void approve(Long id, Long approverId);
    void delete(Long id, Long userId);
}
