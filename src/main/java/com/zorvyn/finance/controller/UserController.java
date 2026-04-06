package com.zorvyn.finance.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zorvyn.finance.constant.MessageConstants;
import com.zorvyn.finance.dto.request.RegisterRequest;
import com.zorvyn.finance.dto.request.UpdateUserRequest;
import com.zorvyn.finance.dto.response.ApiResponse;
import com.zorvyn.finance.dto.response.UserResponse;
import com.zorvyn.finance.dto.response.ErrorResponse;
import com.zorvyn.finance.service.interfaces.UserService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * User Management API endpoints.
 * ADMIN-only endpoints for creating, reading, updating, and deleting users.
 * All endpoints require JWT authentication with ADMIN role.
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "Bearer Auth")
@Tag(name = "Users", description = "User management endpoints - ADMIN only")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * POST /api/users
     * Create a new user with specified name, email, password, and role.
     */
    @PostMapping
    @Operation(
        summary = "Create new user",
        description = "Creates a new user account with the specified details. " +
            "User can be assigned any role (VIEWER, ANALYST, ADMIN). " +
            "Email must be unique in the system. " +
            "Requires ADMIN authentication."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "User created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error - FIN-001 fullName blank | FIN-002 fullName too short | FIN-003 fullName too long | " +
                "FIN-004 email blank | FIN-005 invalid email | FIN-006 password blank | FIN-007 password too short | " +
                "FIN-008 role null | FIN-021 duplicate email",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - missing or invalid JWT token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - insufficient permissions (not ADMIN)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody RegisterRequest request) {

        log.info("Incoming request: POST /api/users - email: {}", request.getEmail());
        
        UserResponse user = userService.createUser(request);
        
        log.info("Response sent: status=201 - user created with id: {}", user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(user, MessageConstants.USER_CREATED));
    }

    /**
     * GET /api/users
     * List all users in the system.
     */
    @GetMapping
    @Operation(
        summary = "List all users",
        description = "Retrieves a list of all user accounts in the system. " +
            "Returns user information including name, email, role, and status. " +
            "Requires ADMIN authentication."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "User list retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - missing or invalid JWT token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - insufficient permissions (not ADMIN)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        log.info("Incoming request: GET /api/users");
        
        List<UserResponse> users = userService.getAllUsers();
        
        log.info("Response sent: status=200 - retrieved {} users", users.size());
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * GET /api/users/{id}
     * Get a single user by ID.
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get user by ID",
        description = "Retrieves detailed information about a specific user. " +
            "Returns user's name, email, role, status, and creation timestamp. " +
            "Requires ADMIN authentication."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "User found and returned successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - missing or invalid JWT token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - insufficient permissions (not ADMIN)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Not found - FIN-022 user not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "User ID") @PathVariable Long id) {
        log.info("Incoming request: GET /api/users/{} - userId: {}", id, id);
        
        UserResponse user = userService.getUserById(id);
        
        log.info("Response sent: status=200 - user found");
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    /**
     * PUT /api/users/{id}
     * Update user name and/or active status.
     */
    @PutMapping("/{id}")
    @Operation(
        summary = "Update user",
        description = "Updates a user's name and/or active status. " +
            "Both fields are optional - send only the fields you want to update. " +
            "Requires ADMIN authentication."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "User updated successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error - FIN-002 fullName too short | FIN-003 fullName too long",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - missing or invalid JWT token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - insufficient permissions (not ADMIN)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Not found - FIN-022 user not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @Parameter(description = "User ID") @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        log.info("Incoming request: PUT /api/users/{} - userId: {}", id, id);
        
        UserResponse user = userService.updateUser(id, request);
        
        log.info("Response sent: status=200 - user updated");
        return ResponseEntity.ok(ApiResponse.success(user, MessageConstants.USER_UPDATED));
    }

    /**
     * DELETE /api/users/{id}
     * Soft-delete a user (marks as inactive).
     */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete user",
        description = "Soft-deletes a user by marking the account as inactive. " +
            "The user record remains in the database but cannot be used for login. " +
            "Requires ADMIN authentication."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "User deleted successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - missing or invalid JWT token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - insufficient permissions (not ADMIN)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Not found - FIN-022 user not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @Parameter(description = "User ID") @PathVariable Long id) {
        log.info("Incoming request: DELETE /api/users/{} - userId: {}", id, id);
        
        userService.deleteUser(id);
        
        log.info("Response sent: status=200 - user deleted");
        return ResponseEntity.ok(ApiResponse.success(null, MessageConstants.USER_DELETED));
    }
}
