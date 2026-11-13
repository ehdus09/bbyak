package com.dgsw.java.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "Approvals")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Approval {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", unique = true)
    private Shift shiftId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createAt;

    private Approval(Shift shiftId, User approver) {
        this.shiftId = shiftId;
        this.approver = approver;
    }

    public static Approval create(Shift shiftId, User approver) {
        return new Approval(shiftId, approver);
    }
}
