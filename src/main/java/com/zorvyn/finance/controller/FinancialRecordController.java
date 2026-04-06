package com.zorvyn.finance.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zorvyn.finance.constant.MessageConstants;
import com.zorvyn.finance.dto.request.FinancialRecordRequest;
import com.zorvyn.finance.dto.response.ApiResponse;
import com.zorvyn.finance.dto.response.FinancialRecordResponse;
import com.zorvyn.finance.dto.response.ErrorResponse;
import com.zorvyn.finance.model.TransactionType;
import com.zorvyn.finance.service.interfaces.FinancialRecordService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/records")
@SecurityRequirement(name = "Bearer Auth")
@Tag(name = "Financial Records", description = "Financial record management endpoints - VIEWER/ANALYST read, ADMIN write")
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    public FinancialRecordController(FinancialRecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * POST /api/records
     * Create a new financial record (ADMIN only).
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Create new financial record",
        description = "Creates a new financial transaction record (INCOME or EXPENSE). " +
            "Requires ADMIN role. Creator information is automatically captured from the authenticated user."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Financial record created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error - FIN-011 amount null | FIN-012 amount invalid | FIN-013 amount format invalid | " +
                "FIN-014 type null | FIN-016 category blank | FIN-017 category too long | FIN-018 date null | FIN-019 notes too long",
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
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> create(
            @Valid @RequestBody FinancialRecordRequest request,
            Authentication authentication) {

        String email = authentication.getName();
        log.info("Incoming request: POST /api/records - creator: {}, type: {}, amount: {}", 
            email, request.getType(), request.getAmount());

        FinancialRecordResponse record = recordService.create(request, email);
        
        log.info("Response sent: status=201 - record created with id: {}", record.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(record, MessageConstants.RECORD_CREATED));
    }


    /**
     * GET /api/records
     * List all financial records with optional filtering.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('VIEWER','ANALYST','ADMIN')")
    @Operation(
        summary = "List financial records",
        description = "Retrieves paginated list of financial records with optional filtering by type, category, and date range. " +
            "Accessible to VIEWER, ANALYST, and ADMIN roles."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Records retrieved successfully",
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
    public ResponseEntity<ApiResponse<Page<FinancialRecordResponse>>> getAll(
            @Parameter(description = "Filter by transaction type (INCOME or EXPENSE)") 
            @RequestParam(required = false) TransactionType type,
            
            @Parameter(description = "Filter by category name")
            @RequestParam(required = false) String category,
            
            @Parameter(description = "Filter from date (inclusive, format: yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            
            @Parameter(description = "Filter to date (inclusive, format: yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            
            @Parameter(description = "Zero-based page number")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size (number of records per page)")
            @RequestParam(defaultValue = "10") int size) {

        log.info("Incoming request: GET /api/records - type: {}, category: {}, from: {}, to: {}, page: {}, size: {}",
            type, category, from, to, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<FinancialRecordResponse> records = recordService.getAll(type, category, from, to, pageable);
        
        log.info("Response sent: status=200 - retrieved {} records from page {}", records.getNumberOfElements(), page);
        return ResponseEntity.ok(ApiResponse.success(records));
    }

    /**
     * GET /api/records/{id}
     * Get a single financial record by ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('VIEWER','ANALYST','ADMIN')")
    @Operation(
        summary = "Get financial record by ID",
        description = "Retrieves detailed information about a specific financial record. " +
            "Accessible to VIEWER, ANALYST, and ADMIN roles."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Record found and returned successfully",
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
            responseCode = "404",
            description = "Not found - FIN-022 record not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> getById(
            @Parameter(description = "Financial record ID") @PathVariable Long id) {
        log.info("Incoming request: GET /api/records/{} - recordId: {}", id, id);
        
        FinancialRecordResponse record = recordService.getById(id);
        
        log.info("Response sent: status=200 - record found");
        return ResponseEntity.ok(ApiResponse.success(record));
    }


    /**
     * PUT /api/records/{id}
     * Update an existing financial record (ADMIN only).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Update financial record",
        description = "Updates an existing financial record with new values. " +
            "All fields are required in the request body. " +
            "Requires ADMIN role."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Record updated successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error - FIN-011 amount null | FIN-012 amount invalid | FIN-013 amount format invalid | " +
                "FIN-014 type null | FIN-016 category blank | FIN-017 category too long | FIN-018 date null | FIN-019 notes too long",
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
            description = "Not found - FIN-022 record not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<FinancialRecordResponse>> update(
            @Parameter(description = "Financial record ID") @PathVariable Long id,
            @Valid @RequestBody FinancialRecordRequest request) {

        log.info("Incoming request: PUT /api/records/{} - recordId: {}, type: {}, amount: {}", 
            id, id, request.getType(), request.getAmount());

        FinancialRecordResponse record = recordService.update(id, request);
        
        log.info("Response sent: status=200 - record updated");
        return ResponseEntity.ok(ApiResponse.success(record, MessageConstants.RECORD_UPDATED));
    }

    /**
     * DELETE /api/records/{id}
     * Delete a financial record (ADMIN only).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Delete financial record",
        description = "Deletes a financial record from the system. " +
            "Requires ADMIN role. This is a permanent operation."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Record deleted successfully",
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
            description = "Not found - FIN-022 record not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Server error - FIN-999 unexpected error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(description = "Financial record ID") @PathVariable Long id) {
        log.info("Incoming request: DELETE /api/records/{} - recordId: {}", id, id);
        
        recordService.delete(id);
        
        log.info("Response sent: status=200 - record deleted");
        return ResponseEntity.ok(ApiResponse.success(null, MessageConstants.RECORD_DELETED));
    }
}
