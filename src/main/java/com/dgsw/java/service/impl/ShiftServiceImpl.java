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
import com.dgsw.java.exception.*;
import com.dgsw.java.repository.ApprovalRepository;
import com.dgsw.java.repository.RoomRepository;
import com.dgsw.java.repository.ShiftRepository;
import com.dgsw.java.repository.UserRepository;
import com.dgsw.java.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ShiftServiceImpl implements ShiftService {
    private final ShiftRepository shiftRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;

    @Override
    public ShiftDetailResponse getDetail(Long id) {
        Shift shift = getShift(id);
        Approval approval = null;

        if (shift.getStatus() == ShiftStatus.APPROVED) {
            approval = approvalRepository.findByShift_Id(id).orElseThrow(ApprovalDataInconsistentException::new);
        }
        return ShiftDetailResponse.from(shift, approval);
    }

    @Override
    public List<ShiftResponse> getAllShifts() {
        return shiftRepository.findAll().stream().map(ShiftResponse::from).toList();
    }

    @Override
    @Transactional
    public ShiftResponse update(Long id, ShiftUpdateRequest request) {
        Shift shift = getShift(id);

        if (shift.getStatus() != ShiftStatus.PENDING) {
            throw new ShiftNotPendingException();
        }

        Room room = roomRepository.findById(request.getRoomId()).orElseThrow(RoomNotFoundException::new);

        if (room.isInUse()) {
            throw new RoomInUseException();
        }

        Set<Long> participantIds = new LinkedHashSet<>(request.getParticipantIds());
        User applicant = shift.getUser();
        participantIds.remove(applicant.getId());
        List<User> participants = participantIds.isEmpty() ? List.of() : userRepository.findByIdIn(participantIds);

        if (participants.size() != participantIds.size()) {
            throw new StudentNotFoundException();
        }

        boolean includesNonStudent = participants.stream().anyMatch(user -> user.getRole() != Role.STUDENT);

        if (applicant.getRole() != Role.STUDENT || includesNonStudent) {
            throw new ParticipantNotStudentException();
        }

        shift.update(room, request.getReason().trim(), request.getCheckPoint(), participants);
        shiftRepository.flush();
        return ShiftResponse.from(shift);
    }

    private Shift getShift(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidInputException();
        }
        return shiftRepository.findById(id).orElseThrow(ShiftNotFoundException::new);
    }

    @Override
    @Transactional
    public void cancelApproval(Long id) {
        Shift shift = getShift(id);

        if (shift.getStatus() != ShiftStatus.APPROVED) {
            throw new ShiftNotApprovedException();
        }

        Approval approval = approvalRepository.findByShift_Id(id).orElseThrow(ApprovalDataInconsistentException::new);
        shift.cancelApproval();
        approvalRepository.delete(approval);
        shift.getRoom().markAvailable();
    }

    @Override
    @Transactional
    public void approve(Long id, Long approverId) {
        Shift shift = getShift(id);

        if (shift.getStatus() != ShiftStatus.PENDING) {
            throw new ShiftNotPendingException();
        }

        if (approverId == null || approverId <= 0) {
            throw new InvalidInputException();
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new InvalidInputException("승인자를 찾을 수 없습니다."));

        if (approver.getRole() != Role.TEACHER) {
            throw new InvalidInputException("선생님만 실이동 신청을 승인할 수 있습니다.");
        }

        if (shift.getRoom().isInUse()) {
            throw new RoomInUseException();
        }

        shift.approve();
        shift.getRoom().markInUse();
        approvalRepository.save(Approval.create(shift, approver));
    }
}
