package com.dgsw.java.repository;

import com.dgsw.java.domain.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomMoveRepository extends JpaRepository<Room, Long> {
}
