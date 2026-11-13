package com.dgsw.java.controller;

import com.dgsw.java.dto.response.RoomMoveResponse;
import com.dgsw.java.service.RoomMoveService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RoomMoveController {
    private final RoomMoveService roomMoveService;

    public RoomMoveController(RoomMoveService roomMoveService) {
        this.roomMoveService = roomMoveService;
    }

    @GetMapping("/get-all-room-moves")
    public ResponseEntity<List<RoomMoveResponse>> getAllRoomMoves() {
        return ResponseEntity.ok(roomMoveService.getAllRoomMoves());
    }
}
