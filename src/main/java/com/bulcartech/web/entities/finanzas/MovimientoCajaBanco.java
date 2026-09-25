package com.bulcartech.web.entities.finanzas;

import com.bulcartech.web.entities.seguridad.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "movimientos_caja_bancos", schema = "finanzas")
public class MovimientoCajaBanco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_financiera_id", nullable = false)
    private com.bulcartech.web.entities.finanzas.CuentaFinanciera cuentaFinanciera;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_id", nullable = false)
    private com.bulcartech.web.entities.general.Almacen almacen;

    @Column(name = "tipo_movimiento", nullable = false, length = 10)
    private String tipoMovimiento;

    @Column(name = "concepto", length = 200)
    private String concepto;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "origen_tabla", length = 50)
    private String origenTabla;

    @Column(name = "origen_id")
    private Long origenId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id", nullable = true)
    private User registradoPor;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "saldo_anterior", precision = 12, scale = 2)
    private BigDecimal saldoAnterior;

    @Column(name = "saldo_posterior", precision = 12, scale = 2)
    private BigDecimal saldoPosterior;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "operacion_uuid")
    private UUID operacionUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movimiento_reversion_id")
    private MovimientoCajaBanco movimientoReversion;

    @PrePersist
    void prePersist() {
        fecha = fecha == null ? LocalDate.now() : fecha;
        createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }
}
