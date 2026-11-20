package com.dgsw.java.repository;

import com.dgsw.java.config.JpaAuditingConfig;
import com.dgsw.java.domain.Room;
import com.dgsw.java.domain.Shift;
import com.dgsw.java.domain.User;
import com.dgsw.java.domain.enums.CheckPoint;
import com.dgsw.java.domain.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.sql.init.mode=never")
@Import(JpaAuditingConfig.class)
class ShiftRepositoryTest {

    @Autowired
    private ShiftRepository shiftRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Test
    void getAllShifts() {
        User user = userRepository.save(User.create("홍길동", 1, 1, 1, Role.STUDENT));
        Room room = roomRepository.save(Room.create("교실"));
        shiftRepository.save(Shift.create(user, room, "수업", CheckPoint.AFTERNOON, List.of()));

        List<Shift> shifts = shiftRepository.findAll();

        assertThat(shifts)
                .hasSize(1)
                .extracting(Shift::getReason)
                .containsExactly("수업");
    }
}
