package com.dgsw.java.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Entity
@Table(
        name = "shift_participants",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_shift_participant",
                columnNames = {"shift_id", "user_id"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShiftParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", nullable = false)
    private Shift shift;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private ShiftParticipant(Shift shift, User user) {
        this.shift = shift;
        this.user = user;
    }

    public static ShiftParticipant create(
            @NonNull Shift shift,
            @NonNull User user
    ) {
        return new ShiftParticipant(shift, user);
    }
}
