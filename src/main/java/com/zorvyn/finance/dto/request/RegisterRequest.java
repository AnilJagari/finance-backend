package com.zorvyn.finance.dto.request;

import com.zorvyn.finance.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Request body for user registration endpoint.
 * Used by ADMIN users to create new user accounts.
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "FULL_NAME_BLANK")
    @Size(min = 2, message = "FULL_NAME_TOO_SHORT")
    @Size(max = 100, message = "FULL_NAME_TOO_LONG")
    @Schema(
        description = "Full name of the user (2-100 characters)",
        example = "Jane Smith"
    )
    private String fullName;

    @NotBlank(message = "EMAIL_BLANK")
    @Email(message = "EMAIL_INVALID")
    @Schema(
        description = "User's unique email address",
        example = "jane.smith@example.com"
    )
    private String email;

    @NotBlank(message = "PASSWORD_BLANK")
    @Size(min = 6, message = "PASSWORD_TOO_SHORT")
    @Schema(
        description = "Account password (minimum 6 characters)",
        example = "SecurePassword123"
    )
    private String password;

    @NotNull(message = "ROLE_NULL")
    @Schema(
        description = "User role determining access level",
        allowableValues = {"VIEWER", "ANALYST", "ADMIN"},
        example = "ANALYST"
    )
    private Role role;
}