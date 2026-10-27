package com.bulcartech.web.entities.comercial;

import com.bulcartech.web.entities.finanzas.CuentaFinanciera;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Un intento de pago de Checkout Pro asociado a una venta. */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "pagos", schema = "comercial", indexes = {
        @Index(name = "pagos_venta_idx", columnList = "venta_id"),
        @Index(name = "pagos_estado_idx", columnList = "status_mp")
})
public class Pagos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id", nullable = false)
    private Venta venta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_financiera_id", nullable = false)
    private CuentaFinanciera cuentaFinanciera;

    @Column(name = "external_reference", nullable = false, unique = true, length = 80)
    private String externalReference;

    @Column(name = "preference_id", unique = true, length = 100)
    private String preferenceId;

    @Column(name = "payment_id", unique = true, length = 40)
    private String paymentId;

    @Column(name = "init_point", length = 1000)
    private String initPoint;

    @Column(name = "status_mp", nullable = false, length = 30)
    private String statusMp;

    @Column(name = "medio_de_pago", length = 50)
    private String medioDePago;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "aplicado", nullable = false)
    private boolean aplicado;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = createdAt == null ? now : createdAt;
        updatedAt = now;
        moneda = moneda == null ? "PEN" : moneda;
        statusMp = statusMp == null ? "creando" : statusMp;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
