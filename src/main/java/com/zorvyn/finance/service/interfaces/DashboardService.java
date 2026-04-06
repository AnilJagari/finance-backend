package com.zorvyn.finance.service.interfaces;

import com.zorvyn.finance.dto.response.DashboardResponse;

/**
 * Dashboard summary service for financial analytics.
 */
public interface DashboardService {
    /**
     * Generate comprehensive dashboard summary including:
     * - Total income and expenses with net balance
     * - Income/expense breakdown by category
     * - Monthly trends for the last 12 months
     * - 10 most recent transaction activities
     * 
     * @return dashboard response with aggregated financial data
     * @throws FinanceException if data retrieval fails
     */
    DashboardResponse getSummary();
}
