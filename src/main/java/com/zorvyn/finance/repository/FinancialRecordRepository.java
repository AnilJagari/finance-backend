package com.zorvyn.finance.repository;

import com.zorvyn.finance.model.FinancialRecord;
import com.zorvyn.finance.repository.custom.FinancialRecordCustomRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface FinancialRecordRepository
        extends JpaRepository<FinancialRecord, Long>,
                FinancialRecordCustomRepository {

}