package com.zorvyn.finance.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard error response body for failed API requests.
 * Contains error code and human-readable error message.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {

    @Schema(
        description = "Application-specific error code (e.g., FIN-001, FIN-004, etc.)",
        example = "FIN-001"
    )
    private String errorCode;

    @Schema(
        description = "Human-readable error message describing the error",
        example = "fullName must not be blank"
    )
    private String errorMessage;
}