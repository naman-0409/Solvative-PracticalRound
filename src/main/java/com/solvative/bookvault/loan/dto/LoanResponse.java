package com.solvative.bookvault.loan.dto;

import com.solvative.bookvault.loan.LoanStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record LoanResponse(
        UUID id,
        UUID bookId,
        String bookTitle,
        UUID memberId,
        String memberName,
        LocalDateTime borrowedAt,
        LocalDateTime dueDate,
        LocalDateTime returnedAt,
        LoanStatus status) {
}
