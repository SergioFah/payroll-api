package com.sergiofah.payroll.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "funcionarios")
public class Employee {
    @Id
    private Long id;

    @Column(name = "matricula", length = 30, nullable = false, unique = true)
    private String registration;

    @Column(name = "nome" ,length = 150, nullable = false)
    private String name;

    @Column(name = "cpf", length = 14, nullable = false, unique = true)
    private String cpf;

    @Column(name = "orgao", length = 60)
    private String department;

    @Column(name = "lotacao", length = 120)
    private String station;

    @Column(name = "dt_admissao")
    private LocalDate admissionDate;
}
