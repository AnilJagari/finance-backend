package com.zorvyn.finance.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Response body containing comprehensive financial dashboard summary.
 * Includes income/expense summaries, category breakdowns, and monthly trends.
 */
@Data
@Builder
public class DashboardResponse {

    @Schema(
        description = "Total income across all time periods",
        example = "25000.00"
    )
    private BigDecimal totalIncome;

    @Schema(
        description = "Total expenses across all time periods",
        example = "18500.50"
    )
    private BigDecimal totalExpenses;

    @Schema(
        description = "Net balance (income minus expenses)",
        example = "6499.50"
    )
    private BigDecimal netBalance;

    @Schema(
        description = "Income breakdown by category",
        example = "{\"Salary\": 20000, \"Freelance\": 5000}"
    )
    private Map<String, BigDecimal> incomeByCategory;

    @Schema(
        description = "Expense breakdown by category",
        example = "{\"Office Supplies\": 1500, \"Utilities\": 2500, \"Travel\": 3000}"
    )
    private Map<String, BigDecimal> expenseByCategory;

    @Schema(
        description = "Monthly income and expense trends"
    )
    private List<MonthlyTrend> monthlyTrends;

    @Schema(
        description = "Most recent financial transactions"
    )
    private List<FinancialRecordResponse> recentActivity;

    /**
     * Monthly financial trend data.
     */
    @Data
    @Builder
    public static class MonthlyTrend {

        @Schema(
            description = "Month identifier in YYYY-MM format",
            example = "2026-03"
        )
        private String month;

        @Schema(
            description = "Total income for this month",
            example = "5000.00"
        )
        private BigDecimal income;

        @Schema(
            description = "Total expenses for this month",
            example = "3200.50"
        )
        private BigDecimal expense;

        @Schema(
            description = "Net balance for this month (income minus expenses)",
            example = "1799.50"
        )
        private BigDecimal net;
    }
}
