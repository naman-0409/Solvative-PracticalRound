package com.solvative.bookvault.loan;

import com.solvative.bookvault.common.api.ApiResponse;
import com.solvative.bookvault.loan.dto.BorrowLoanRequest;
import com.solvative.bookvault.loan.dto.LoanResponse;
import com.solvative.bookvault.security.AuthenticatedUser;
import com.solvative.bookvault.user.UserRole;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @PreAuthorize("hasRole('LIBRARIAN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<LoanResponse> borrowBook(@Valid @RequestBody BorrowLoanRequest request) {
        return ApiResponse.success(loanService.borrowBook(request));
    }

    @PutMapping("/{id}/return")
    public ApiResponse<LoanResponse> returnBook(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.success(loanService.returnBook(id, user.getMemberId(), user.getRole() == UserRole.LIBRARIAN));
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ApiResponse<Page<LoanResponse>> getOverdueLoans(
            @PageableDefault(sort = "dueDate") Pageable pageable) {
        return ApiResponse.success(loanService.getOverdueLoans(pageable));
    }
}
