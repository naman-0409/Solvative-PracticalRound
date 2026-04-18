package com.solvative.bookvault.security;

import com.solvative.bookvault.user.UserRole;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class AuthenticatedUser implements UserDetails {

    private final UUID userId;
    private final String username;
    private final String password;
    private final UserRole role;
    private final UUID memberId;

    public AuthenticatedUser(UUID userId, String username, String password, UserRole role, UUID memberId) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.memberId = memberId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UserRole getRole() {
        return role;
    }

    public UUID getMemberId() {
        return memberId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
