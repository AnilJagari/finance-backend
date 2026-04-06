package com.zorvyn.finance.service.impl;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zorvyn.finance.constant.ErrorCodeEnum;
import com.zorvyn.finance.dto.request.FinancialRecordRequest;
import com.zorvyn.finance.dto.response.FinancialRecordResponse;
import com.zorvyn.finance.exception.FinanceException;
import com.zorvyn.finance.model.FinancialRecord;
import com.zorvyn.finance.model.TransactionType;
import com.zorvyn.finance.model.User;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.UserRepository;
import com.zorvyn.finance.service.interfaces.FinancialRecordService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class FinancialRecordServiceImpl implements FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserRepository userRepository;

    @Override
    public FinancialRecordResponse create(FinancialRecordRequest request, String creatorEmail) {
        log.info("Creating financial record for user: {}", creatorEmail);

        // Verify the creator exists in DB
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> {
                    log.warn("Creator not found with email: {}", creatorEmail);
                    return new FinanceException(
                            ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorCode(),
                            "Creator user not found with email: " + creatorEmail,
                            HttpStatus.NOT_FOUND
                    );
                });

        // Verify creator account is still active
        if (!creator.isActive()) {
            log.warn("Inactive user attempted to create record: {}", creatorEmail);
            throw new FinanceException(
                    ErrorCodeEnum.ACCOUNT_INACTIVE.getErrorCode(),
                    ErrorCodeEnum.ACCOUNT_INACTIVE.getErrorMessage(),
                    HttpStatus.FORBIDDEN
            );
        }

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .date(request.getDate())
                .notes(request.getNotes())
                .createdBy(creator)
                .deleted(false)
                .build();

        FinancialRecordResponse response = toResponse(recordRepository.save(record));
        log.info("Financial record created successfully with id: {}", response.getId());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialRecordResponse getById(Long id) {
        log.info("Fetching financial record with id: {}", id);
        return toResponse(findActiveOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FinancialRecordResponse> getAll(TransactionType type,
                                                 String category,
                                                 LocalDate from,
                                                 LocalDate to,
                                                 Pageable pageable) {
        log.info("Fetching financial records - type: {}, category: {}, from: {}, to: {}",
                type, category, from, to);
        return recordRepository
                .findAllWithFilters(type, category, from, to, pageable)
                .map(this::toResponse);
    }

    @Override
    public FinancialRecordResponse update(Long id, FinancialRecordRequest request) {
        log.info("Updating financial record with id: {}", id);

        FinancialRecord record = findActiveOrThrow(id);

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory().trim());
        record.setDate(request.getDate());
        record.setNotes(request.getNotes());

        FinancialRecordResponse response = toResponse(recordRepository.save(record));
        log.info("Financial record updated successfully with id: {}", id);
        return response;
    }

    @Override
    public void delete(Long id) {
        log.info("Soft deleting financial record with id: {}", id);

        FinancialRecord record = findActiveOrThrow(id);

        // Soft delete preserves record for audit trail and regulatory compliance
        record.setDeleted(true);
        recordRepository.save(record);

        log.info("Financial record soft deleted successfully with id: {}", id);
    }

    // ─── Helper Methods ───────────────────────────────────────────────────────

    private FinancialRecord findActiveOrThrow(Long id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Financial record not found with id: {}", id);
                    return new FinanceException(
                            ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorCode(),
                            "Financial record not found with id: " + id,
                            HttpStatus.NOT_FOUND
                    );
                });

        // Soft-deleted records are treated as non-existent to prevent accidental access
        if (record.isDeleted()) {
            log.warn("Attempted access to soft-deleted record with id: {}", id);
            throw new FinanceException(
                    ErrorCodeEnum.RESOURCE_NOT_FOUND.getErrorCode(),
                    "Financial record not found with id: " + id,
                    HttpStatus.NOT_FOUND
            );
        }

        return record;
    }

    private FinancialRecordResponse toResponse(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .notes(record.getNotes())
                .createdByName(record.getCreatedBy().getFullName())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}