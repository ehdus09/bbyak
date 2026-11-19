package com.dgsw.java.dto.response;

import com.dgsw.java.domain.ShiftParticipant;
import com.dgsw.java.domain.User;
import lombok.Builder;
import lombok.Getter;

import java.util.Comparator;
import java.util.List;

@Getter
@Builder
public class StudentResponse {
    private Long id;
    private String name;
    private int grade;
    private int classNum;
    private int number;

    public static StudentResponse from(User user) {
        return StudentResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .grade(user.getGrade())
                .classNum(user.getClassNum())
                .number(user.getNumber())
                .build();
    }

    static List<StudentResponse> fromParticipants(List<ShiftParticipant> participants) {
        return participants.stream()
                .map(ShiftParticipant::getUser)
                .sorted(Comparator.comparing(User::getId))
                .map(StudentResponse::from)
                .toList();
    }
}
