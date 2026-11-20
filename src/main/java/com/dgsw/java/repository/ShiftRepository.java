package com.dgsw.java.repository;

import com.dgsw.java.domain.Shift;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shift s where s.id = :id")
    Optional<Shift> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"user", "room", "participants.user"})
    @Query("""
            select shift from Shift shift
            where shift.createdAt >= :start and shift.createdAt < :end
            order by shift.createdAt desc, shift.id desc
            """)
    List<Shift> findAllForExport(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @EntityGraph(attributePaths = {"user", "room", "participants.user"})
    List<Shift> findAllByUser_IdOrderByCreatedAtDesc(Long userId);
}
