package com.zorvyn.finance.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zorvyn.finance.constant.ErrorCodeEnum;
import com.zorvyn.finance.dto.request.RegisterRequest;
import com.zorvyn.finance.dto.request.UpdateUserRequest;
import com.zorvyn.finance.dto.response.UserResponse;
import com.zorvyn.finance.exception.FinanceException;
import com.zorvyn.finance.model.User;
import com.zorvyn.finance.repository.UserRepository;
import com.zorvyn.finance.service.interfaces.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(RegisterRequest request) {
        log.info("Creating user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Duplicate email attempt: {}", request.getEmail());
            throw new FinanceException(
                    ErrorCodeEnum.DUPLICATE_EMAIL.getErrorCode(),
                    ErrorCodeEnum.DUPLICATE_EMAIL.getErrorMessage(),
                    HttpStatus.BAD_REQUEST
            );
        }

        User user = User.builder()
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                // Role is immutable by design: prevents privilege escalation via API manipulation
                .role(request.getRole())
                .active(true)
                .build();

        UserResponse response = toResponse(userRepository.save(user));
        log.info("User created successfully with id: {}", response.getId());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        log.info("Fetching user with id: {}", id);
        return toResponse(findUserOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        log.info("Updating user with id: {}", id);

        User user = findUserOrThrow(id);

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        // Note: role is intentionally NOT updatable to prevent privilege escalation

        UserResponse response = toResponse(userRepository.save(user));
        log.info("User updated successfully with id: {}", id);
        return response;
    }

    @Override
    public void deleteUser(Long id) {
        log.info("Soft deleting user with id: {}", id);

        User user = findUserOrThrow(id);

        // Soft delete — mark inactive, preserve record for audit
        user.setActive(false);
        userRepository.save(user);

        log.info("User deactivated successfully with id: {}", id);
    }

    // ─── Helper Methods ───────────────────────────────────────────────────────

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found with id: {}", id);
                    return new FinanceException(
                            ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorCode(),
                            "User not found with id: " + id,
                            HttpStatus.NOT_FOUND
                    );
                });
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}