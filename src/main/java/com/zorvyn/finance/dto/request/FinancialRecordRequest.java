package com.zorvyn.finance.dto.request;

import com.zorvyn.finance.model.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request body for creating and updating financial records.
 * All fields are required except notes.
 */
@Data
public class FinancialRecordRequest {

    @NotNull(message = "AMOUNT_NULL")
    @DecimalMin(value = "0.01", message = "AMOUNT_INVALID")
    @Digits(integer = 13, fraction = 2, message = "AMOUNT_FORMAT_INVALID")
    @Schema(
        description = "Transaction amount (must be greater than 0, max 13 digits with 2 decimal places)",
        example = "1500.50"
    )
    private BigDecimal amount;

    @NotNull(message = "TYPE_NULL")
    @Schema(
        description = "Type of financial transaction",
        allowableValues = {"INCOME", "EXPENSE"},
        example = "EXPENSE"
    )
    private TransactionType type;

    @NotBlank(message = "CATEGORY_BLANK")
    @Size(max = 100, message = "CATEGORY_TOO_LONG")
    @Schema(
        description = "Transaction category (1-100 characters)",
        example = "Office Supplies"
    )
    private String category;

    @NotNull(message = "DATE_NULL")
    @Schema(
        description = "Transaction date (format: yyyy-MM-dd)",
        example = "2026-04-06"
    )
    private LocalDate date;

    @Size(max = 500, message = "NOTES_TOO_LONG")
    @Schema(
        description = "Optional notes about the transaction (max 500 characters)",
        example = "Q1 2026 office supplies purchase",
        nullable = true
    )
    private String notes;
}