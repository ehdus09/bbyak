package com.dgsw.java.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StudentResponse {
    private Long id;
    private String name;
    private int grade;
    private int classNum;
    private int number;
}
