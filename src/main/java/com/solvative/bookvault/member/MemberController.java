package com.solvative.bookvault.member;

import com.solvative.bookvault.common.api.ApiResponse;
import com.solvative.bookvault.common.exception.BusinessRuleViolationException;
import com.solvative.bookvault.loan.LoanService;
import com.solvative.bookvault.loan.dto.LoanResponse;
import com.solvative.bookvault.member.dto.MemberRequest;
import com.solvative.bookvault.member.dto.MemberResponse;
import com.solvative.bookvault.security.AuthenticatedUser;
import com.solvative.bookvault.user.UserRole;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final LoanService loanService;

    public MemberController(MemberService memberService, LoanService loanService) {
        this.memberService = memberService;
        this.loanService = loanService;
    }

    @GetMapping
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ApiResponse<List<MemberResponse>> getMembers() {
        return ApiResponse.success(memberService.getMembers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ApiResponse<MemberResponse> getMember(@PathVariable UUID id) {
        return ApiResponse.success(memberService.getMember(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('LIBRARIAN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MemberResponse> createMember(@Valid @RequestBody MemberRequest request) {
        return ApiResponse.success(memberService.createMember(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ApiResponse<MemberResponse> updateMember(@PathVariable UUID id, @Valid @RequestBody MemberRequest request) {
        return ApiResponse.success(memberService.updateMember(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ApiResponse<Void> deleteMember(@PathVariable UUID id) {
        memberService.deleteMember(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('LIBRARIAN')")
    public ApiResponse<List<MemberResponse>> searchMembers(@RequestParam("q") String query) {
        return ApiResponse.success(memberService.searchMembers(query));
    }

    @GetMapping("/{id}/loans")
    public ApiResponse<List<LoanResponse>> getMemberLoans(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        if (user.getRole() == UserRole.MEMBER && (user.getMemberId() == null || !user.getMemberId().equals(id))) {
            throw new BusinessRuleViolationException("Members can only view their own loan history");
        }
        return ApiResponse.success(loanService.getLoanHistory(id));
    }
}
