package com.bulcartech.web.entities.rrhh;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "conceptos_planilla", schema = "rrhh")
public class ConceptoPlanilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 20)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "tipo", nullable = false, length = 15)
    private String tipo;

    @Column(name = "afecta_essalud", nullable = false)
    private Boolean afectaEssalud;

    @Column(name = "afecta_renta", nullable = false)
    private Boolean afectaRenta;
}

