package com.zorvyn.finance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Request body for user login endpoint.
 * Required for obtaining JWT authentication token.
 */
@Data
public class LoginRequest {

    @NotBlank(message = "EMAIL_BLANK")
    @Email(message = "EMAIL_INVALID")
    @Schema(
        description = "User's registered email address",
        example = "john.smith@example.com"
    )
    private String email;

    @NotBlank(message = "PASSWORD_BLANK")
    @Schema(
        description = "User's account password (minimum 6 characters)",
        example = "SecurePassword123"
    )
    private String password;
}