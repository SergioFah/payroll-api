package com.sergiofah.payroll.repository;

import com.sergiofah.payroll.model.EmployeeRubric;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRubricRepository extends JpaRepository<EmployeeRubric, Long> {

    @Query("""
    SELECT er
    FROM EmployeeRubric er
    JOIN er.employee e
    JOIN er.rubric r
    WHERE er.month = :month AND er.year = :year
    """)
    Page<EmployeeRubric> findByMonthAndYear(
            @Param("month") Integer month,
            @Param("year") Integer year,
            Pageable pageable
    );

}