package com.dgsw.java.controller;

import com.dgsw.java.domain.enums.CheckPoint;
import com.dgsw.java.domain.enums.ShiftStatus;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.service.ShiftService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeacherShiftController.class)
class ShiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShiftService shiftService;

    @Test
    void getAllShifts() throws Exception {
        List<ShiftResponse> response = List.of(
                ShiftResponse.builder()
                        .id(1L)
                        .roomId(1L)
                        .roomName("교실")
                        .reason("수업")
                        .checkPoint(CheckPoint.AFTERNOON)
                        .status(ShiftStatus.PENDING)
                        .build()
        );
        given(shiftService.getAllShifts()).willReturn(response);

        mockMvc.perform(get("/api/teacher/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].roomId").value(1))
                .andExpect(jsonPath("$[0].roomName").value("교실"))
                .andExpect(jsonPath("$[0].reason").value("수업"))
                .andExpect(jsonPath("$[0].checkPoint").value("AFTERNOON"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }
}
