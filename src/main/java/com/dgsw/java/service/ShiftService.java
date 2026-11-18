package com.dgsw.java.service;

import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftResponse;

public interface ShiftService {
    ShiftResponse update(Long id, ShiftUpdateRequest request);
}
