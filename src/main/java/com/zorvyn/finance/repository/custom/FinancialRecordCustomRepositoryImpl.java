package com.zorvyn.finance.repository.custom;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.zorvyn.finance.model.FinancialRecord;
import com.zorvyn.finance.model.TransactionType;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Repository
public class FinancialRecordCustomRepositoryImpl implements FinancialRecordCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    
    @Override
    public Page<FinancialRecord> findAllWithFilters(
            TransactionType type,
            String category,
            LocalDate from,
            LocalDate to,
            Pageable pageable) {

        log.info("Finding records with filters - type: {}, category: {}, from: {}, to: {}, page: {}, size: {}",
            type, category, from, to, pageable.getPageNumber(), pageable.getPageSize());
        
        StringBuilder jpql = new StringBuilder("""
                SELECT r FROM FinancialRecord r
                WHERE r.deleted = false
                """);

        List<Object> params = new ArrayList<>();
        int paramIndex = 1;

        if (type != null) {
            jpql.append(" AND r.type = ?").append(paramIndex++);
            params.add(type);
            log.debug("Adding type filter: {}", type);
        }
        if (category != null && !category.isBlank()) {
            jpql.append(" AND LOWER(r.category) = LOWER(?").append(paramIndex++).append(")");
            params.add(category);
            log.debug("Adding category filter: {}", category);
        }
        if (from != null) {
            jpql.append(" AND r.date >= ?").append(paramIndex++);
            params.add(from);
            log.debug("Adding from date filter: {}", from);
        }
        if (to != null) {
            jpql.append(" AND r.date <= ?").append(paramIndex++);
            params.add(to);
            log.debug("Adding to date filter: {}", to);
        }

        jpql.append(" ORDER BY r.date DESC, r.createdAt DESC");

        // ── Data query ───────────────────────────────────────────────────────
        TypedQuery<FinancialRecord> dataQuery =
                entityManager.createQuery(jpql.toString(), FinancialRecord.class);

        for (int i = 0; i < params.size(); i++) {
            dataQuery.setParameter(i + 1, params.get(i));
        }

        dataQuery.setFirstResult((int) pageable.getOffset());
        dataQuery.setMaxResults(pageable.getPageSize());

        List<FinancialRecord> results = dataQuery.getResultList();

       
        StringBuilder countJpql = new StringBuilder("""
                SELECT COUNT(r) FROM FinancialRecord r
                WHERE r.deleted = false
                """);

       
        int countParamIndex = 1;
        List<Object> countParams = new ArrayList<>();

        if (type != null) {
            countJpql.append(" AND r.type = ?").append(countParamIndex++);
            countParams.add(type);
        }
        if (category != null && !category.isBlank()) {
            countJpql.append(" AND LOWER(r.category) = LOWER(?").append(countParamIndex++).append(")");
            countParams.add(category);
        }
        if (from != null) {
            countJpql.append(" AND r.date >= ?").append(countParamIndex++);
            countParams.add(from);
        }
        if (to != null) {
            countJpql.append(" AND r.date <= ?").append(countParamIndex);
            countParams.add(to);
        }

        TypedQuery<Long> countQuery =
                entityManager.createQuery(countJpql.toString(), Long.class);

        for (int i = 0; i < countParams.size(); i++) {
            countQuery.setParameter(i + 1, countParams.get(i));
        }

        long total = countQuery.getSingleResult();

        log.info("Records query completed - found {} records (total: {})", results.size(), total);
        return new PageImpl<>(results, pageable, total);
    }

    
    @Override
    public BigDecimal sumByType(TransactionType type) {
        log.info("Summing amounts by transaction type: {}", type);
        
        TypedQuery<BigDecimal> query = entityManager.createQuery("""
                SELECT COALESCE(SUM(r.amount), 0)
                FROM FinancialRecord r
                WHERE r.deleted = false
                  AND r.type = :type
                """, BigDecimal.class);

        query.setParameter("type", type);
        BigDecimal result = query.getSingleResult();
        
        log.info("Sum calculated for type {}: {}", type, result);
        return result;
    }

    
    @Override
    public List<Object[]> getCategoryTotals() {
        log.info("Fetching category totals");
        
        List<Object[]> results = entityManager.createQuery("""
                SELECT r.category, r.type, SUM(r.amount)
                FROM FinancialRecord r
                WHERE r.deleted = false
                GROUP BY r.category, r.type
                ORDER BY SUM(r.amount) DESC
                """, Object[].class)
                .getResultList();
        
        log.info("Category totals retrieved - {} categories found", results.size());
        return results;
    }

    
    @Override
    public List<Object[]> getMonthlyTrends(LocalDate since) {
        log.info("Fetching monthly trends since: {}", since);
        
        List<Object[]> results = entityManager.createQuery("""
                SELECT YEAR(r.date), MONTH(r.date), r.type, SUM(r.amount)
                FROM FinancialRecord r
                WHERE r.deleted = false
                  AND r.date >= :since
                GROUP BY YEAR(r.date), MONTH(r.date), r.type
                ORDER BY YEAR(r.date), MONTH(r.date)
                """, Object[].class)
                .setParameter("since", since)
                .getResultList();
        
        log.info("Monthly trends retrieved - {} months found", results.size());
        return results;
    }

    
    @Override
    public List<FinancialRecord> findRecentActivity(Pageable pageable) {
        log.info("Fetching recent activity - page: {}, size: {}", 
            pageable.getPageNumber(), pageable.getPageSize());
        
        List<FinancialRecord> results = entityManager.createQuery("""
                SELECT r FROM FinancialRecord r
                WHERE r.deleted = false
                ORDER BY r.createdAt DESC
                """, FinancialRecord.class)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();
        
        log.info("Recent activity retrieved - {} records found", results.size());
        return results;
    }
}