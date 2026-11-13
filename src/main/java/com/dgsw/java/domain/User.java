package com.dgsw.java.domain;

import com.dgsw.java.domain.enums.Role;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int grade;

    @Column(name = "class_name", nullable = false)
    private int classNum;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;

    private User(String name, int grade, int classNum, int number, Role role) {
        this.name = name;
        this.grade = grade;
        this.classNum = classNum;
        this.number = number;
        this.role = role;
    }

    public static User create(@NonNull String name, int grade, int classNum, int number, @NonNull Role role) {
        return new User(name, grade, classNum, number, role);
    }
}
