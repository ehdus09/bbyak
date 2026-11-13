package com.dgsw.java.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;


@Entity
@Table(name = "approvals")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Approval extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", unique = true, nullable = false)
    private Shift shift;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver;


    private Approval(Shift shift, User approver) {
        this.shift = shift;
        this.approver = approver;
    }

    public static Approval create(@NonNull Shift shift,@NonNull User approver) {
        return new Approval(shift, approver);
    }
}
