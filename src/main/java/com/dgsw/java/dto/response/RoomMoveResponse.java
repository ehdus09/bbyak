package com.dgsw.java.dto.response;

import com.dgsw.java.domain.Room;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RoomMoveResponse {
    private Long id;
    private String name;
    private boolean inUse;

    public static RoomMoveResponse from(Room room) {
        return RoomMoveResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .inUse(room.isInUse())
                .build();
    }
}
