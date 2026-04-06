package com.zorvyn.finance;

import com.zorvyn.finance.constant.ErrorCodeEnum;
import com.zorvyn.finance.dto.request.RegisterRequest;
import com.zorvyn.finance.dto.response.UserResponse;
import com.zorvyn.finance.exception.FinanceException;
import com.zorvyn.finance.model.Role;
import com.zorvyn.finance.model.User;
import com.zorvyn.finance.repository.UserRepository;
import com.zorvyn.finance.service.impl.UserServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .email("viewer@test.com")
                .fullName("Test Viewer")
                .password("hashed")
                .role(Role.VIEWER)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createUser_success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("viewer@test.com");
        request.setFullName("Test Viewer");
        request.setPassword("password123");
        request.setRole(Role.VIEWER);

        when(userRepository.existsByEmail("viewer@test.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserResponse response = userService.createUser(request);

        assertThat(response.getEmail()).isEqualTo("viewer@test.com");
        assertThat(response.getRole()).isEqualTo(Role.VIEWER);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_duplicateEmail_throwsFinanceException() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("viewer@test.com");
        request.setFullName("Test Viewer");
        request.setPassword("password123");
        request.setRole(Role.VIEWER);

        when(userRepository.existsByEmail("viewer@test.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(FinanceException.class)
                .satisfies(ex -> {
                    FinanceException fe = (FinanceException) ex;
                    assertThat(fe.getHttpStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(fe.getErrorCode()).isEqualTo(ErrorCodeEnum.DUPLICATE_EMAIL.getErrorCode());
                });
    }

    @Test
    void getUserById_notFound_throwsFinanceException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(FinanceException.class)
                .satisfies(ex -> {
                    FinanceException fe = (FinanceException) ex;
                    assertThat(fe.getHttpStatus()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(fe.getErrorCode()).isEqualTo(ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorCode());
                });
    }

    @Test
    void deleteUser_softDeletesUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        userService.deleteUser(1L);

        assertThat(sampleUser.isActive()).isFalse();
        verify(userRepository).save(sampleUser);
    }
}