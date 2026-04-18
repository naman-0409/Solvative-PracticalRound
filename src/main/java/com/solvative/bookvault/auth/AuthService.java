package com.solvative.bookvault.auth;

import com.solvative.bookvault.auth.dto.LoginRequest;
import com.solvative.bookvault.auth.dto.LoginResponse;
import com.solvative.bookvault.security.AuthenticatedUser;
import com.solvative.bookvault.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        return new LoginResponse(
                jwtService.generateToken(user),
                user.getUsername(),
                user.getRole(),
                user.getMemberId());
    }
}
