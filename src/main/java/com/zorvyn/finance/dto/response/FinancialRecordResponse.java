package com.zorvyn.finance.dto.response;

import com.zorvyn.finance.model.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response body containing financial record information.
 * Returned by record listing, creation, and update endpoints.
 */
@Data
@Builder
public class FinancialRecordResponse {

    @Schema(
        description = "Unique identifier of the financial record",
        example = "123"
    )
    private Long id;

    @Schema(
        description = "Transaction amount",
        example = "1500.50"
    )
    private BigDecimal amount;

    @Schema(
        description = "Type of transaction (INCOME or EXPENSE)",
        example = "EXPENSE"
    )
    private TransactionType type;

    @Schema(
        description = "Category of the transaction",
        example = "Office Supplies"
    )
    private String category;

    @Schema(
        description = "Date of the transaction",
        example = "2026-04-06"
    )
    private LocalDate date;

    @Schema(
        description = "Optional notes about the transaction",
        example = "Q1 2026 office supplies purchase"
    )
    private String notes;

    @Schema(
        description = "Name of the user who created this record",
        example = "John Smith"
    )
    private String createdByName;

    @Schema(
        description = "Timestamp when the record was created",
        example = "2026-04-06T10:30:45"
    )
    private LocalDateTime createdAt;

    @Schema(
        description = "Timestamp when the record was last updated",
        example = "2026-04-06T14:15:30"
    )
    private LocalDateTime updatedAt;
}
