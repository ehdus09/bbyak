package com.dgsw.java.service;

import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftResponse;

import java.util.List;

public interface ShiftService {
    List<ShiftResponse> getAllShifts();

    ShiftResponse update(Long id, ShiftUpdateRequest request);
}
