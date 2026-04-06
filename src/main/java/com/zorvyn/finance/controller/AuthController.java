package com.zorvyn.finance.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zorvyn.finance.constant.MessageConstants;
import com.zorvyn.finance.dto.request.LoginRequest;
import com.zorvyn.finance.dto.response.ApiResponse;
import com.zorvyn.finance.dto.response.AuthResponse;
import com.zorvyn.finance.dto.response.ErrorResponse;
import com.zorvyn.finance.service.interfaces.AuthService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * Authentication API endpoints.
 * Provides user login functionality to obtain JWT tokens.
 * No authentication required for these endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "User authentication endpoints - login to obtain JWT token")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/login
     * Authenticates user with email and password, returns JWT token.
     * 
     * @param request Login credentials (email and password)
     * @return JWT token and authenticated user information
     */
    @PostMapping("/login")
    @Operation(
        summary = "User login",
        description = "Authenticates a user with email and password. " +
            "Returns a JWT token (valid for 24 hours) and user information. " +
            "Use the returned token in the Authorization header for subsequent API calls."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Login successful - returns JWT token and user info",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error - FIN-004 email blank | FIN-005 invalid email | FIN-006 password blank | FIN-020 invalid credentials",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        log.info("Incoming request: POST /api/auth/login - email: {}", request.getEmail());
        
        AuthResponse auth = authService.login(request);
        
        log.info("Response sent: status=200 - login successful");
        return ResponseEntity.ok(ApiResponse.success(auth, MessageConstants.LOGIN_SUCCESS));
    }
}
