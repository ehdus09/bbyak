package com.dgsw.java.domain;

import com.dgsw.java.domain.enums.CheckPoint;
import com.dgsw.java.domain.enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "shifts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Shift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id")
    private Room roomId;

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
}
