package com.dgsw.java.service.impl;

import com.dgsw.java.dto.response.RoomMoveResponse;
import com.dgsw.java.repository.RoomMoveRepository;
import com.dgsw.java.service.RoomMoveService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomMoveServiceImpl implements RoomMoveService {
    private final RoomMoveRepository roomMoveRepository;

    public RoomMoveServiceImpl(RoomMoveRepository roomMoveRepository) {
        this.roomMoveRepository = roomMoveRepository;
    }

    @Override
    public List<RoomMoveResponse> getAllRoomMoves() {
        return roomMoveRepository.findAll().stream().map(RoomMoveResponse::from).toList();
    }
}
