package com.sergiofah.payroll.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PayrollConsolidated {
    private String registration;
    private Integer month;
    private Integer year;
    private BigDecimal totalVantagens;
    private BigDecimal totalDescontos;
    private String detalhes;
}
