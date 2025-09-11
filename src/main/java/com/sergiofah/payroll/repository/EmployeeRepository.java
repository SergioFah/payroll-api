package com.sergiofah.payroll.repository;

import com.sergiofah.payroll.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByRegistration(String registration);
}
