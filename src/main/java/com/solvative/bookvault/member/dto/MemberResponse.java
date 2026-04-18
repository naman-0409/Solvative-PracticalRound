package com.solvative.bookvault.member.dto;

import com.solvative.bookvault.member.MembershipStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public record MemberResponse(
        UUID id,
        String email,
        String name,
        MembershipStatus membershipStatus,
        LocalDateTime joinedAt) {
}
