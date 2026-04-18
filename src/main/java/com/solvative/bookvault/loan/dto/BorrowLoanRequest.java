package com.solvative.bookvault.loan.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record BorrowLoanRequest(
        @NotNull(message = "Book id is required")
        UUID bookId,
        @NotNull(message = "Member id is required")
        UUID memberId) {
}
