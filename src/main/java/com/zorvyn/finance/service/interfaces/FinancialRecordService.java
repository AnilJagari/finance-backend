package com.zorvyn.finance.service.interfaces;

import com.zorvyn.finance.dto.request.FinancialRecordRequest;
import com.zorvyn.finance.dto.response.FinancialRecordResponse;
import com.zorvyn.finance.model.TransactionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/**
 * Financial record management service for transaction tracking.
 * 
 * Uses soft delete pattern: records are marked inactive but preserved for audit trail.
 */
public interface FinancialRecordService {

    /**
     * Create a new financial record.
     * 
     * @param request record details (amount, type, category, date, notes)
     * @param creatorEmail email of the user creating the record
     * @return created record response
     * @throws FinanceException if creator not found or account inactive
     */
    FinancialRecordResponse create(FinancialRecordRequest request, String creatorEmail);

    /**
     * Retrieve a financial record by ID.
     * 
     * @param id record identifier
     * @return record response
     * @throws FinanceException if record not found or soft-deleted
     */
    FinancialRecordResponse getById(Long id);

    /**
     * Query financial records with optional filtering.
     * 
     * @param type transaction type filter (INCOME or EXPENSE)
     * @param category category name filter
     * @param from start date filter (inclusive)
     * @param to end date filter (inclusive)
     * @param pageable pagination parameters
     * @return paginated list of records matching criteria
     */
    Page<FinancialRecordResponse> getAll(TransactionType type,
                                         String category,
                                         LocalDate from,
                                         LocalDate to,
                                         Pageable pageable);

    /**
     * Update an existing financial record.
     * 
     * @param id record identifier
     * @param request updated record details
     * @return updated record response
     * @throws FinanceException if record not found or soft-deleted
     */
    FinancialRecordResponse update(Long id, FinancialRecordRequest request);

    /**
     * Soft-delete a financial record (mark inactive, preserve for audit).
     * 
     * @param id record identifier
     * @throws FinanceException if record not found
     */
    void delete(Long id);
}
