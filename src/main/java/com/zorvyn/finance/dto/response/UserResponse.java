package com.zorvyn.finance.dto.response;

import com.zorvyn.finance.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Response body containing user information.
 * Returned by user management and authentication endpoints.
 */
@Data
@Builder
public class UserResponse {

    @Schema(
        description = "Unique identifier of the user",
        example = "42"
    )
    private Long id;

    @Schema(
        description = "User's email address",
        example = "jane.smith@example.com"
    )
    private String email;

    @Schema(
        description = "User's full name",
        example = "Jane Smith"
    )
    private String fullName;

    @Schema(
        description = "User's access level role",
        example = "ANALYST"
    )
    private Role role;

    @Schema(
        description = "Whether the user account is currently active",
        example = "true"
    )
    private boolean active;

    @Schema(
        description = "Timestamp when the user account was created",
        example = "2026-01-15T08:30:00"
    )
    private LocalDateTime createdAt;
}
