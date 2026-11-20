package com.dgsw.java.domain;

import com.dgsw.java.domain.enums.CheckPoint;
import com.dgsw.java.domain.enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "shifts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Shift extends BaseTimeEntity {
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

    @Getter(AccessLevel.NONE)
    @OneToMany(
            mappedBy = "shift",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ShiftParticipant> participants = new   ArrayList<>();

    private Shift(User user, Room room, String reason, CheckPoint checkPoint, ShiftStatus status) {
        this.user = user;
        this.room = room;
        this.reason = reason;
        this.checkPoint = checkPoint;
        this.status = status;
    }

    public static Shift create(@NonNull User user, @NonNull Room room, @NonNull String reason,
                               @NonNull CheckPoint checkPoint, @NonNull List<User> participants) {
        Shift shift = new Shift(user, room, reason, checkPoint, ShiftStatus.PENDING);
        shift.replaceParticipants(participants);
        return shift;
    }

    public List<ShiftParticipant> getParticipants() {
        return List.copyOf(participants);
    }

    public void cancelApproval() {
        this.status = ShiftStatus.PENDING;
    }

    public void update(
            @NonNull Room room,
            @NonNull String reason,
            @NonNull CheckPoint checkPoint,
            @NonNull List<User> users
    ) {
        this.room = room;
        this.reason = reason;
        this.checkPoint = checkPoint;

        replaceParticipants(users);
    }

    public void approve() {
        this.status = ShiftStatus.APPROVED;
    }

    public void reject() {
        this.status = ShiftStatus.REJECTED;
    }

    private void replaceParticipants(List<User> users) {
        List<User> members = new ArrayList<>(users);
        members.addFirst(user);
        Set<Long> requestedIds = members.stream()
                .map(User::getId)
                .collect(Collectors.toSet());

        participants.removeIf(
                participant -> !requestedIds.contains(participant.getUser().getId())
        );

        Set<Long> existingIds = participants.stream()
                .map(participant -> participant.getUser().getId())
                .collect(Collectors.toSet());

        for (User participant : members) {
            if (existingIds.add(participant.getId())) {
                participants.add(ShiftParticipant.create(this, participant));
            }
        }
    }
}
