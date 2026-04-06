package com.zorvyn.finance.repository.custom;

import com.zorvyn.finance.model.FinancialRecord;
import com.zorvyn.finance.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public interface FinancialRecordCustomRepository {

 
    Page<FinancialRecord> findAllWithFilters(
            TransactionType type,
            String category,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );

    
    BigDecimal sumByType(TransactionType type);

    
    List<Object[]> getCategoryTotals();

    
    List<Object[]> getMonthlyTrends(LocalDate since);

    
    List<FinancialRecord> findRecentActivity(Pageable pageable);
}