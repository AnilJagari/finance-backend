package com.zorvyn.finance.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.zorvyn.finance.dto.response.ApiResponse;
import com.zorvyn.finance.dto.response.DashboardResponse;
import com.zorvyn.finance.dto.response.ErrorResponse;
import com.zorvyn.finance.service.interfaces.DashboardService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Financial Dashboard API endpoints.
 * Provides financial summaries and analytics for authenticated users.
 * Accessible to VIEWER, ANALYST, and ADMIN roles.
 */
@Slf4j
@RestController
@RequestMapping("/api/dashboard")
@SecurityRequirement(name = "Bearer Auth")
@Tag(name = "Dashboard", description = "Financial dashboard and analytics endpoints - VIEWER, ANALYST, ADMIN access")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * GET /api/dashboard/summary
     * Get comprehensive financial dashboard summary.
     */
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('VIEWER','ANALYST','ADMIN')")
    @Operation(
        summary = "Get financial dashboard summary",
        description = "Retrieves a comprehensive financial dashboard summary including: " +
            "total income/expenses/net balance, category breakdown by income/expense type, " +
            "monthly trends showing income/expense/net for each month, and recent transactions. " +
            "Accessible to VIEWER, ANALYST, and ADMIN roles."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Dashboard summary retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - missing or invalid JWT token",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - user role must be VIEWER, ANALYST, or ADMIN",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<DashboardResponse>> getSummary() {
        log.info("Incoming request: GET /api/dashboard/summary");
        
        DashboardResponse summary = dashboardService.getSummary();
        
        log.info("Response sent: status=200 - dashboard summary built");
        return ResponseEntity.ok(ApiResponse.success(summary));
    }
}
