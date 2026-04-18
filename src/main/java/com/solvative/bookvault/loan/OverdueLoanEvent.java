package com.solvative.bookvault.loan;

import java.util.UUID;

public record OverdueLoanEvent(UUID loanId, UUID memberId, String bookTitle) {
}
