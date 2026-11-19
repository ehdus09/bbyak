package com.dgsw.java.service.impl;

import com.dgsw.java.domain.Approval;
import com.dgsw.java.domain.Room;
import com.dgsw.java.domain.Shift;
import com.dgsw.java.domain.User;
import com.dgsw.java.domain.enums.Role;
import com.dgsw.java.domain.enums.ShiftStatus;
import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.dto.response.StudentResponse;
import com.dgsw.java.exception.BusinessException;
import com.dgsw.java.repository.ApprovalRepository;
import com.dgsw.java.repository.RoomRepository;
import com.dgsw.java.repository.ShiftRepository;
import com.dgsw.java.repository.UserRepository;
import com.dgsw.java.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShiftServiceImpl implements ShiftService {
    private final ShiftRepository shiftRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;

    @Override
    @Transactional(readOnly = true)
    public ShiftDetailResponse getDetail(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "입력값이 올바르지 않습니다.");
        }

        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "SHIFT_NOT_FOUND", "실이동 신청을 찾을 수 없습니다."));

        List<StudentResponse> participants = shift.getParticipants().stream()
                .map(participant -> participant.getUser())
                .sorted(Comparator.comparing(User::getId))
                .map(this::toStudentResponse)
                .toList();

        ShiftDetailResponse.ShiftDetailResponseBuilder response = ShiftDetailResponse.builder()
                .id(shift.getId())
                .applicant(toStudentResponse(shift.getUser()))
                .roomId(shift.getRoom().getId())
                .roomName(shift.getRoom().getName())
                .reason(shift.getReason())
                .checkPoint(shift.getCheckPoint())
                .status(shift.getStatus())
                .participants(participants)
                .createdAt(shift.getCreatedAt())
                .updatedAt(shift.getUpdatedAt());

        if (shift.getStatus() == ShiftStatus.APPROVED) {
            Approval approval = approvalRepository.findByShift_Id(id)
                    .orElseThrow(() -> new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "APPROVAL_DATA_INCONSISTENT", "승인 정보를 확인할 수 없습니다."));

            response.approverId(approval.getApprover().getId())
                    .approverName(approval.getApprover().getName())
                    .approvedAt(approval.getCreatedAt());
        }

        return response.build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShiftResponse> getAllShifts() {
        return shiftRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ShiftResponse update(Long id, ShiftUpdateRequest request) {
        if (id == null || id <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_INPUT", "입력값이 올바르지 않습니다.");
        }

        Shift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "SHIFT_NOT_FOUND", "실이동 신청을 찾을 수 없습니다."));

        if (shift.getStatus() != ShiftStatus.PENDING) {
            throw new BusinessException(HttpStatus.CONFLICT, "SHIFT_NOT_PENDING", "승인 대기 중인 실이동 신청만 수정할 수 있습니다.");
        }

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND", "이동할 실을 찾을 수 없습니다."));

        if (room.isInUse()) {
            throw new BusinessException(HttpStatus.CONFLICT, "ROOM_IN_USE", "현재 사용 중인 실로는 이동을 신청하거나 수정할 수 없습니다.");
        }

        Set<Long> participantIds = new LinkedHashSet<>(request.getParticipantIds());
        participantIds.add(shift.getUser().getId());
        List<User> participants = userRepository.findByIdIn(participantIds);

        if (participants.size() != participantIds.size()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND", "참여 명단에 존재하지 않는 학생이 포함되어 있습니다.");
        }

        boolean includesNonStudent = participants.stream().anyMatch(user -> user.getRole() != Role.STUDENT);

        if (includesNonStudent) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "PARTICIPANT_NOT_STUDENT", "참여 명단에는 학생만 포함할 수 있습니다.");
        }

        shift.update(room, request.getReason().trim(), request.getCheckPoint(), participants);
        shiftRepository.flush();
        return toResponse(shift);
    }

    private ShiftResponse toResponse(Shift shift) {
        List<StudentResponse> participants = shift.getParticipants().stream()
                .map(participant -> participant.getUser())
                .sorted(Comparator.comparing(User::getId))
                .map(this::toStudentResponse)
                .toList();

        return ShiftResponse.builder()
                .id(shift.getId())
                .applicant(toStudentResponse(shift.getUser()))
                .roomId(shift.getRoom().getId())
                .roomName(shift.getRoom().getName())
                .reason(shift.getReason())
                .checkPoint(shift.getCheckPoint())
                .status(shift.getStatus())
                .participants(participants)
                .createdAt(shift.getCreatedAt())
                .updatedAt(shift.getUpdatedAt())
                .build();
    }

    private StudentResponse toStudentResponse(User user) {
        return StudentResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .grade(user.getGrade())
                .classNum(user.getClassNum())
                .number(user.getNumber())
                .build();
    }
}
