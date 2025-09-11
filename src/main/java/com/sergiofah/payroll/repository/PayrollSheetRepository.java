package com.sergiofah.payroll.repository;

import com.sergiofah.payroll.entity.PayrollSheet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollSheetRepository extends JpaRepository<PayrollSheet, Long> {
}