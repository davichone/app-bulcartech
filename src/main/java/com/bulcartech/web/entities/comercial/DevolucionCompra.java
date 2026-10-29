package com.bulcartech.web.entities.comercial;

import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.entities.finanzas.CuentaFinanciera;
import com.bulcartech.web.entities.general.Almacen;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "devoluciones_compra", schema = "comercial")
public class DevolucionCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compra_id", nullable = false)
    private Compra compra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_id", nullable = false)
    private Almacen almacen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_financiera_id")
    private CuentaFinanciera cuentaFinanciera;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private User usuario;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 200)
    private String motivo;

    @Column(name = "monto_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoTotal;

    @Column(name = "monto_aplicado_cxp", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoAplicadoCxp;

    @Column(name = "monto_reintegrado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoReintegrado;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void pre() {
        fecha = fecha == null ? LocalDate.now() : fecha;
        estado = estado == null ? "registrada" : estado;
        createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }
}
