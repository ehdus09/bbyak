package com.dgsw.java.service.impl;

import com.dgsw.java.domain.Room;
import com.dgsw.java.domain.Shift;
import com.dgsw.java.domain.User;
import com.dgsw.java.domain.enums.CheckPoint;
import com.dgsw.java.domain.enums.Role;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.repository.ShiftRepository;
import com.dgsw.java.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ShiftServiceImplTest {

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ShiftServiceImpl shiftService;

    @Test
    void getMyShifts_success() {
        // given
        Long userId = 1L;
        User user = User.create("홍길동", 2, 4, 1, Role.STUDENT);
        Room room = Room.create("프로젝트 3실");
        Shift shift = Shift.create(user, room, "회의", CheckPoint.AFTERNOON, List.of());

        given(userRepository.existsById(userId)).willReturn(true);
        given(shiftRepository.findAllByUser_IdOrderByCreatedAtDesc(userId)).willReturn(List.of(shift));

        // when
        List<ShiftResponse> result = shiftService.getMyShifts(userId);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getReason()).isEqualTo("회의");
        assertThat(result.get(0).getRoomName()).isEqualTo("프로젝트 3실");
    }
}
