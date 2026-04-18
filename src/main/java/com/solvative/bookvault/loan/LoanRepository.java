package com.solvative.bookvault.loan;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, UUID> {

    @EntityGraph(attributePaths = {"book", "member"})
    Optional<Loan> findWithBookAndMemberById(UUID id);

    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findByDueDateBeforeAndReturnedAtIsNull(LocalDateTime dateTime, Pageable pageable);

    @EntityGraph(attributePaths = {"book", "member"})
    List<Loan> findByMemberIdOrderByBorrowedAtDesc(UUID memberId);

    long countByMemberIdAndStatus(UUID memberId, LoanStatus status);

    @EntityGraph(attributePaths = {"book", "member"})
    List<Loan> findByStatusAndDueDateBefore(LoanStatus status, LocalDateTime dateTime);
}
