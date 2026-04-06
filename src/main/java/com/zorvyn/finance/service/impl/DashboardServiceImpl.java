package com.zorvyn.finance.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zorvyn.finance.constant.ErrorCodeEnum;
import com.zorvyn.finance.dto.response.DashboardResponse;
import com.zorvyn.finance.dto.response.FinancialRecordResponse;
import com.zorvyn.finance.exception.FinanceException;
import com.zorvyn.finance.model.TransactionType;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.service.interfaces.DashboardService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final FinancialRecordRepository recordRepository;

    @Override
    public DashboardResponse getSummary() {
        log.info("Building dashboard summary");

        try {
            // ── 1. Totals ──────────────────────────────────────────────────────
            BigDecimal totalIncome   = recordRepository.sumByType(TransactionType.INCOME);
            BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);
            BigDecimal netBalance    = totalIncome.subtract(totalExpenses);

            log.info("Totals calculated - income: {}, expenses: {}, net: {}",
                    totalIncome, totalExpenses, netBalance);

            // ── 2. Category breakdowns ─────────────────────────────────────────
            Map<String, BigDecimal> incomeByCategory  = new LinkedHashMap<>();
            Map<String, BigDecimal> expenseByCategory = new LinkedHashMap<>();

            List<Object[]> categoryRows = recordRepository.getCategoryTotals();
            for (Object[] row : categoryRows) {
                String category      = (String) row[0];
                TransactionType type = (TransactionType) row[1];
                BigDecimal total     = (BigDecimal) row[2];

                if (type == TransactionType.INCOME) {
                    incomeByCategory.put(category, total);
                } else {
                    expenseByCategory.put(category, total);
                }
            }

            log.info("Category breakdown - {} income categories, {} expense categories",
                    incomeByCategory.size(), expenseByCategory.size());

            // ── 3. Monthly trends (last 12 months) ────────────────────────────
            LocalDate since = LocalDate.now().minusMonths(12).withDayOfMonth(1);
            List<Object[]> trendRows = recordRepository.getMonthlyTrends(since);

            Map<String, DashboardResponse.MonthlyTrend> trendMap = new LinkedHashMap<>();

            for (Object[] row : trendRows) {
                int year             = ((Number) row[0]).intValue();
                int month            = ((Number) row[1]).intValue();
                TransactionType type = (TransactionType) row[2];
                BigDecimal amount    = (BigDecimal) row[3];

                String key = String.format("%04d-%02d", year, month);

                trendMap.computeIfAbsent(key, k -> DashboardResponse.MonthlyTrend.builder()
                        .month(k)
                        .income(BigDecimal.ZERO)
                        .expense(BigDecimal.ZERO)
                        .net(BigDecimal.ZERO)
                        .build());

                DashboardResponse.MonthlyTrend trend = trendMap.get(key);
                if (type == TransactionType.INCOME) {
                    trend.setIncome(amount);
                } else {
                    trend.setExpense(amount);
                }
                trend.setNet(trend.getIncome().subtract(trend.getExpense()));
            }

            log.info("Monthly trends built for {} months", trendMap.size());

            // ── 4. Recent activity (last 10 records) ──────────────────────────
            List<FinancialRecordResponse> recentActivity = recordRepository
                    .findRecentActivity(PageRequest.of(0, 10))
                    .stream()
                    .map(r -> FinancialRecordResponse.builder()
                            .id(r.getId())
                            .amount(r.getAmount())
                            .type(r.getType())
                            .category(r.getCategory())
                            .date(r.getDate())
                            .notes(r.getNotes())
                            .createdByName(r.getCreatedBy().getFullName())
                            .createdAt(r.getCreatedAt())
                            .updatedAt(r.getUpdatedAt())
                            .build())
                    .toList();

            log.info("Dashboard summary built successfully");

            return DashboardResponse.builder()
                    .totalIncome(totalIncome)
                    .totalExpenses(totalExpenses)
                    .netBalance(netBalance)
                    .incomeByCategory(incomeByCategory)
                    .expenseByCategory(expenseByCategory)
                    .monthlyTrends(new ArrayList<>(trendMap.values()))
                    .recentActivity(recentActivity)
                    .build();

        } catch (FinanceException ex) {
            // Re-throw FinanceExceptions as-is
            log.warn("FinanceException during dashboard build: {}", ex.getMessage());
            throw ex;

        } catch (Exception ex) {
            log.error("Unexpected error while building dashboard summary: {}", ex.toString(), ex);
            throw new FinanceException(
                    ErrorCodeEnum.GENERIC_ERROR.getErrorCode(),
                    ErrorCodeEnum.GENERIC_ERROR.getErrorMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}