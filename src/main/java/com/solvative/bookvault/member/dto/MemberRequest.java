package com.solvative.bookvault.member.dto;

import com.solvative.bookvault.member.MembershipStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MemberRequest(
        @Email(message = "Email must be valid")
        @NotBlank(message = "Email is required")
        String email,
        @NotBlank(message = "Name is required")
        String name,
        @NotNull(message = "Membership status is required")
        MembershipStatus membershipStatus) {
}
