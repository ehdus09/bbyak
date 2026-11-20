package com.dgsw.java.service.impl;

import com.dgsw.java.domain.Approval;
import com.dgsw.java.domain.Room;
import com.dgsw.java.domain.Shift;
import com.dgsw.java.domain.User;
import com.dgsw.java.domain.enums.Role;
import com.dgsw.java.domain.enums.ShiftStatus;
import com.dgsw.java.dto.request.ShiftCreateRequest;
import com.dgsw.java.dto.request.ShiftUpdateRequest;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.dto.response.ShiftResponse;
import com.dgsw.java.exception.*;
import com.dgsw.java.repository.ApprovalRepository;
import com.dgsw.java.repository.RoomRepository;
import com.dgsw.java.repository.ShiftRepository;
import com.dgsw.java.repository.UserRepository;
import com.dgsw.java.service.ShiftExcelExporter;
import com.dgsw.java.service.ShiftService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ShiftServiceImpl implements ShiftService {
    private final ShiftRepository shiftRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;
    private final ShiftExcelExporter shiftExcelExporter;

    @Override
    public ShiftDetailResponse getDetail(Long id) {
        validateShiftId(id);
        Shift shift = shiftRepository.findById(id).orElseThrow(ShiftNotFoundException::new);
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
    public List<ShiftResponse> getMyShifts(Long userId) {
        if (userId == null || userId <= 0) {
            throw new InvalidInputException();
        }
        if (!userRepository.existsById(userId)) {
            throw new StudentNotFoundException();
        }

        return shiftRepository.findAllByUser_IdOrderByCreatedAtDesc(userId).stream().map(ShiftResponse::from).toList();

    }

    @Override
    public byte[] excelExport(LocalDate requestDate) {
        List<Shift> shifts = shiftRepository.findAllForExport(requestDate.atStartOfDay(), requestDate.plusDays(1).atStartOfDay());
        List<Long> approvedShiftIds = shifts.stream()
                .filter(shift -> shift.getStatus() == ShiftStatus.APPROVED)
                .map(Shift::getId)
                .toList();
        Map<Long, Approval> approvalsByShiftId = approvedShiftIds.isEmpty() ? Map.of()
                : approvalRepository.findAllByShift_IdIn(approvedShiftIds).stream()
                        .collect(Collectors.toMap(approval -> approval.getShift().getId(), Function.identity()));

        List<ShiftDetailResponse> rows = shifts.stream()
                .map(shift -> {
                    Approval approval = approvalsByShiftId.get(shift.getId());
                    if (shift.getStatus() == ShiftStatus.APPROVED && approval == null) {
                        throw new ApprovalDataInconsistentException();
                    }
                    return ShiftDetailResponse.from(shift, approval);
                })
                .toList();
        return shiftExcelExporter.write(rows);
    }

    @Override
    @Transactional
    public ShiftResponse create(ShiftCreateRequest request) {
        User applicant = userRepository.findById(request.getUserId()).orElseThrow(StudentNotFoundException::new);
        Room room = roomRepository.findById(request.getRoomId()).orElseThrow(RoomNotFoundException::new);

        if (room.isInUse()) {
            throw new RoomInUseException();
        }

        Set<Long> participantIds = new LinkedHashSet<>(request.getParticipantIds());
        participantIds.remove(applicant.getId());
        List<User> participants = participantIds.isEmpty() ? List.of() : userRepository.findByIdIn(participantIds);

        if (participants.size() != participantIds.size()) {
            throw new StudentNotFoundException();
        }

        boolean includesNonStudent = participants.stream().anyMatch(user -> user.getRole() != Role.STUDENT);

        if (applicant.getRole() != Role.STUDENT || includesNonStudent) {
            throw new ParticipantNotStudentException();
        }

        Shift shift = Shift.create(applicant, room, request.getReason().trim(), request.getCheckPoint(), participants);
        return ShiftResponse.from(shiftRepository.save(shift));
    }

    @Override
    @Transactional
    public ShiftResponse update(Long id, ShiftUpdateRequest request) {
        Shift shift = getPendingShiftForUpdate(id);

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

    private void validateShiftId(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidInputException();
        }
    }

    private Shift getShiftForUpdate(Long id) {
        validateShiftId(id);
        return shiftRepository.findByIdForUpdate(id).orElseThrow(ShiftNotFoundException::new);
    }

    private Shift getPendingShiftForUpdate(Long id) {
        Shift shift = getShiftForUpdate(id);
        if (shift.getStatus() != ShiftStatus.PENDING) {
            throw new ShiftNotPendingException();
        }
        return shift;
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        Shift shift = getShiftForUpdate(id);
        if (!Objects.equals(shift.getUser().getId(), userId)) {
            throw new InvalidDeleteRequestException();
        }

        if (shift.getStatus() != ShiftStatus.PENDING) {
            throw new ShiftNotPendingException();
        }
        shiftRepository.delete(shift);
    }

    @Override
    @Transactional
    public void cancelApproval(Long id) {
        Shift shift = getShiftForUpdate(id);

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
        Shift shift = getPendingShiftForUpdate(id);
        User approver = getTeacherApprover(approverId);
        if (shift.getRoom().isInUse()) {
            throw new RoomInUseException();
        }

        shift.approve();
        shift.getRoom().markInUse();
        approvalRepository.save(Approval.create(shift, approver));
    }

    @Override
    @Transactional
    public void reject(Long id, Long approverId) {
        Shift shift = getPendingShiftForUpdate(id);
        getTeacherApprover(approverId);
        shift.reject();
    }

    private User getTeacherApprover(Long approverId) {
        if (approverId == null || approverId <= 0) {
            throw new InvalidInputException();
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(ApproverNotFoundException::new);

        if (approver.getRole() != Role.TEACHER) {
            throw new ApproverNotTeacherException();
        }

        return approver;
    }
}
