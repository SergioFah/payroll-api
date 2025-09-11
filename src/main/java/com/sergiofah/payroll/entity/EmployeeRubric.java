package com.sergiofah.payroll.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "funcionario_rubrica")
public class EmployeeRubric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "funcionario_id", nullable = false)
    public Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rubrica_id", nullable = false)
    public Rubric rubric;

    @Column(name = "competencia_ano", nullable = false)
    public Integer year;

    @Column(name = "competencia_mes", nullable = false)
    public Integer month;

    @Column(name = "valor", nullable = false, precision = 14, scale = 2)
    public BigDecimal amount;

    @Column(name = "status", length = 20)
    public String status = "ATIVO";
}

