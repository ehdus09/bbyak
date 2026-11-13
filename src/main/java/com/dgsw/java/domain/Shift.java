package com.dgsw.java.domain;

import com.dgsw.java.domain.enums.CheckPoint;
import com.dgsw.java.domain.enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "shifts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Shift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CheckPoint checkPoint;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ShiftStatus status;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime createAt;

    private Shift(User user, Room room, String reason, CheckPoint checkPoint, ShiftStatus status) {
        this.user = user;
        this.room = room;
        this.reason = reason;
        this.checkPoint = checkPoint;
        this.status = status;
    }

    public static Shift create(User user, Room room, String reason, CheckPoint checkPoint) {
        return new Shift(user, room, reason, checkPoint, ShiftStatus.PENDING);
    }
}
