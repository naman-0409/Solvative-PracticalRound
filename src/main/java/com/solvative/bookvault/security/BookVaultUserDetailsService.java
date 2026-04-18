package com.solvative.bookvault.security;

import com.solvative.bookvault.user.AppUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class BookVaultUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public BookVaultUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return appUserRepository.findByUsername(username)
                .map(user -> new AuthenticatedUser(
                        user.getId(),
                        user.getUsername(),
                        user.getPassword(),
                        user.getRole(),
                        user.getMember() == null ? null : user.getMember().getId()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
