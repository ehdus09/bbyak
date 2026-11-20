package com.dgsw.java.controller;

import com.dgsw.java.exception.ShiftNotApprovedException;
import com.dgsw.java.service.ShiftService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeacherShiftController.class)
class TeacherShiftControllerTest {
    private static final String URL = "/api/teacher/shifts/{id}/approval";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShiftService shiftService;

    @Test
    void cancelApproval_success() throws Exception {
        // given
        Long shiftId = 1L;

        // when
        ResultActions result = mockMvc.perform(MockMvcRequestBuilders.delete(URL, shiftId));

        // then
        result.andExpect(status().isNoContent())
                .andExpect(content().string(""));
        BDDMockito.then(shiftService).should().cancelApproval(shiftId);
    }

    @Test
    void cancelApproval_notApproved() throws Exception {
        // given
        Long shiftId = 1L;
        BDDMockito.willThrow(new ShiftNotApprovedException()).given(shiftService).cancelApproval(shiftId);

        // when
        ResultActions result = mockMvc.perform(MockMvcRequestBuilders.delete(URL, shiftId));

        // then
        result.andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SHIFT_NOT_APPROVED"));
    }
}
