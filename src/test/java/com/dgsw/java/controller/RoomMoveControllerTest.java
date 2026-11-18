package com.dgsw.java.controller;

import com.dgsw.java.dto.response.RoomMoveResponse;
import com.dgsw.java.service.RoomMoveService;
import com.dgsw.java.service.ShiftService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoomMoveController.class)
class RoomMoveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomMoveService roomMoveService;

    @MockitoBean
    private ShiftService shiftService;

    @Test
    void getAllRoomMoves() throws Exception {
        List<RoomMoveResponse> response = List.of(
                RoomMoveResponse.builder()
                        .id(1L)
                        .name("교실")
                        .inUse(false)
                        .build(),
                RoomMoveResponse.builder()
                        .id(2L)
                        .name("도서관")
                        .inUse(true)
                        .build()
        );
        given(roomMoveService.getAllRoomMoves()).willReturn(response);

        mockMvc.perform(get("/api/v1/room-moves/get-all-room-moves"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("교실"))
                .andExpect(jsonPath("$[0].inUse").value(false))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("도서관"))
                .andExpect(jsonPath("$[1].inUse").value(true));
    }
}
