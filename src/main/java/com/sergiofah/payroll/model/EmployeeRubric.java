package com.sergiofah.payroll.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "funcionario_rubrica")
public class EmployeeRubric {
    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rubrica_id", nullable = false)
    private Rubric rubric;

    @Column(name = "competencia_ano", nullable = false)
    private Integer year;

    @Column(name = "competencia_mes", nullable = false)
    private Integer month;

    @Column(name = "valor", nullable = false, precision = 14, scale = 2)
    private BigDecimal value;

    @Column(name = "status", length = 20)
    private String status = "ATIVO";
}
