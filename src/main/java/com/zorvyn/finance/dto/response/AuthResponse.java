package com.zorvyn.finance.dto.response;

import com.zorvyn.finance.constant.SecurityConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response body for successful authentication.
 * Contains JWT token and authenticated user information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    @Schema(
        description = "JWT authentication token (valid for 24 hours)",
        example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
    )
    private String token;

    @Schema(
        description = "Token type (always 'Bearer')",
        example = "Bearer"
    )
    private String tokenType = SecurityConstants.TOKEN_TYPE;

    @Schema(
        description = "Authenticated user information"
    )
    private UserResponse user;
}
