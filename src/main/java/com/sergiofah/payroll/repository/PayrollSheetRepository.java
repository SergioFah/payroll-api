package com.sergiofah.payroll.repository;

import com.sergiofah.payroll.entity.Employee;
import com.sergiofah.payroll.entity.PayrollSheet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PayrollSheetRepository extends JpaRepository<PayrollSheet, Long> {
    Optional<PayrollSheet> findByExecutionId(Long executionId);
}