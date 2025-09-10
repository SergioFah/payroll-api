package com.sergiofah.payroll.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "relatorio_financeiro_exec")
public class FinancialReport {
    @Id
    @Column(name = "execution_id", nullable = false)
    private Long id;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id", nullable = false)
    private Employee employee;

    @Id
    @Column(name = "competencia_ano", nullable = false)
    private Integer year;

    @Id
    @Column(name = "competencia_mes", nullable = false)
    private Integer month;

    @Column(name = "total_vantagens", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAdvantages;

    @Column(name = "total_descontos", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDiscounts;

    @Column(name = "liquido", nullable = false, precision = 14, scale = 2)
    private BigDecimal netValue;

    @Column(name = "detalhe", columnDefinition = "jsonb", nullable = false)
    private String detail;
}
