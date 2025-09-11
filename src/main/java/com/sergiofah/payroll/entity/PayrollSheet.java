package com.sergiofah.payroll.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "relatorio_financeiro_exec")
@AllArgsConstructor
public class PayrollSheet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "execution_id", nullable = false)
    private Long executionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id", nullable = false)
    private Employee employee;

    @Column(name = "competencia_ano", nullable = false)
    private Integer year;

    @Column(name = "competencia_mes", nullable = false)
    private Integer month;

    @Column(name = "total_vantagens", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAdvantages;

    @Column(name = "total_descontos", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDiscounts;

    @Column(name = "liquido", nullable = false, precision = 14, scale = 2)
    private BigDecimal netValue;

    @Column(name = "detalhe", nullable = false)
    private String details;
}


