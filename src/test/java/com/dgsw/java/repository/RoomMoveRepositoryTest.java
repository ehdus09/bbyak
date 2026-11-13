package com.dgsw.java.repository;

import com.dgsw.java.domain.Room;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RoomMoveRepositoryTest {

    @Autowired
    private RoomMoveRepository roomMoveRepository;

    @Test
    void getAllRoomMoves() {
        roomMoveRepository.save(Room.create("교실"));
        roomMoveRepository.save(Room.create("도서관"));

        List<Room> rooms = roomMoveRepository.findAll();

        assertThat(rooms)
                .hasSize(2)
                .extracting(Room::getName)
                .containsExactlyInAnyOrder("교실", "도서관");
    }
}
