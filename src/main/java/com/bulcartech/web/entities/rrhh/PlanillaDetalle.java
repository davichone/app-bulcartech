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
@Table(name = "planilla_detalle", schema = "rrhh")
public class PlanillaDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planilla_id", nullable = false)
    private com.bulcartech.web.entities.rrhh.Planilla planilla;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empleado_id", nullable = false)
    private com.bulcartech.web.entities.terceros.Empleado empleado;

    @Column(name = "sueldo_base", precision = 10, scale = 2)
    private BigDecimal sueldoBase;

    @Column(name = "total_ingresos", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalIngresos;

    @Column(name = "total_descuentos", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalDescuentos;

    @Column(name = "neto_pagar", nullable = false, precision = 10, scale = 2)
    private BigDecimal netoPagar;

    @Column(name = "dias_trabajados")
    private Integer diasTrabajados;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}

