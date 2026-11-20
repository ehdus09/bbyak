package com.dgsw.java.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Entity
@Table(name = "rooms")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "in_use", nullable = false)
    private boolean inUse = false;

    private Room(String name, boolean inUse) {
        this.name = name;
        this.inUse = inUse;
    }

    public static Room create(@NonNull String name) {
        return new Room(name, false);
    }

    public void markAvailable() {
        this.inUse = false;
    }

    public void markInUse() {
        this.inUse = true;
    }
}
