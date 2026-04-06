package com.zorvyn.finance.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Standard API response wrapper for all endpoints.
 * Wraps actual data payload with metadata (success flag, message, timestamp).
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    @Schema(
        description = "Indicates whether the request was successful",
        example = "true"
    )
    private boolean success;

    @Schema(
        description = "Human-readable message about the request result",
        example = "Login successful"
    )
    private String message;

    @Schema(
        description = "Actual response data (type depends on endpoint)"
    )
    private T data;

    @Schema(
        description = "Server timestamp when the response was generated",
        example = "2026-04-06T10:30:45.123456"
    )
    private LocalDateTime timestamp;

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Request successful");
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
