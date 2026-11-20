package com.dgsw.java.repository;

import com.dgsw.java.domain.Approval;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalRepository extends JpaRepository<Approval, Long> {
    Optional<Approval> findByShift_Id(Long shiftId);

    @EntityGraph(attributePaths = "approver")
    List<Approval> findAllByShift_IdIn(List<Long> shiftIds);
}
