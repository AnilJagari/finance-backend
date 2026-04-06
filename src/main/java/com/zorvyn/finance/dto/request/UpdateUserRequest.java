package com.zorvyn.finance.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Request body for updating user information.
 * Allows partial updates of fullName and active status.
 * Both fields are optional.
 */
@Data
public class UpdateUserRequest {

    @Size(min = 2, message = "FULL_NAME_TOO_SHORT")
    @Size(max = 100, message = "FULL_NAME_TOO_LONG")
    @Schema(
        description = "Updated full name of the user (2-100 characters, optional)",
        example = "Jane Doe Smith"
    )
    private String fullName;

    @Schema(
        description = "Whether the user account is active (optional)",
        example = "true"
    )
    private Boolean active;
}