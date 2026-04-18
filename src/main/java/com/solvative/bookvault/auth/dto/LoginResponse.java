package com.solvative.bookvault.auth.dto;

import com.solvative.bookvault.user.UserRole;
import java.util.UUID;

public record LoginResponse(String token, String username, UserRole role, UUID memberId) {
}
