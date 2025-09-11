package com.sergiofah.payroll.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "rubricas")
public class Rubric {
    @Id
    private Long id;

    @Column(name = "codigo", length = 20, nullable = false, unique = true)
    private String code;

    @Column(name = "descricao", length = 120, nullable = false)
    private String description;

    @Column(name = "tipo", nullable = false, length = 1)
    private String type; // V = Vantagem, D = Desconto
}
