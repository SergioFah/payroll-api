package com.sergiofah.payroll.repository;

import com.sergiofah.payroll.entity.EmployeeRubric;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRubricRepository extends JpaRepository<EmployeeRubric, Long> {
}