package com.zorvyn.finance.security;

import com.zorvyn.finance.model.User;
import com.zorvyn.finance.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.info("Loading user details for email: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("User not found for email: {}", email);
                    return new UsernameNotFoundException("User not found: " + email);
                });

        if (!user.isActive()) {
            log.warn("User account is inactive for email: {}", email);
            throw new UsernameNotFoundException("User account is inactive: " + email);
        }

        log.info("User details loaded successfully - role: {}", user.getRole());

        // Role is stored as "VIEWER" / "ANALYST" / "ADMIN"
        // Spring Security expects "ROLE_" prefix for @PreAuthorize("hasRole('ADMIN')")
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}
