package com.dgsw.java.service;

import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.dto.response.ShiftResponse;

public interface ShiftService {
    ShiftDetailResponse getDetail(Long id);

    ShiftResponse update(Long id, ShiftUpdateRequest request);
}
