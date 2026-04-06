package com.zorvyn.finance.service.impl;


import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.zorvyn.finance.constant.ErrorCodeEnum;
import com.zorvyn.finance.dto.request.LoginRequest;
import com.zorvyn.finance.dto.response.AuthResponse;
import com.zorvyn.finance.dto.response.UserResponse;
import com.zorvyn.finance.exception.FinanceException;
import com.zorvyn.finance.model.User;
import com.zorvyn.finance.repository.UserRepository;
import com.zorvyn.finance.security.JwtUtils;
import com.zorvyn.finance.service.interfaces.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    @Override
    public AuthResponse login(LoginRequest request) {

        log.info("Login attempt for email: {}", request.getEmail());

        // Authenticate — throws BadCredentialsException if wrong email/password
        // BadCredentialsException is caught by GlobalExceptionHandler
        Authentication authentication;
        try {
            authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException ex) {
            log.warn("Login failed for email: {}", request.getEmail());
            throw new FinanceException(
                    ErrorCodeEnum.INVALID_CREDENTIALS.getErrorCode(),
                    ErrorCodeEnum.INVALID_CREDENTIALS.getErrorMessage(),
                    HttpStatus.UNAUTHORIZED
            );
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Load full user entity from DB
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new FinanceException(
                        ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorCode(),
                        ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorMessage(),
                        HttpStatus.NOT_FOUND
                ));

        // Check if account is active
        if (!user.isActive()) {
            log.warn("Login attempt on inactive account: {}", request.getEmail());
            throw new FinanceException(
                    ErrorCodeEnum.ACCOUNT_INACTIVE.getErrorCode(),
                    ErrorCodeEnum.ACCOUNT_INACTIVE.getErrorMessage(),
                    HttpStatus.FORBIDDEN
            );
        }

        String token = jwtUtils.generateToken(userDetails);

        log.info("Login successful for email: {}", request.getEmail());

        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(userResponse)
                .build();
    }
}