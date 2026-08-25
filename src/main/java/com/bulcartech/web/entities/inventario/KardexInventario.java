package com.bulcartech.web.entities.inventario;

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
@Table(name = "kardex_inventario", schema = "inventario")
public class KardexInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_id", nullable = false)
    private com.bulcartech.web.entities.general.Almacen almacen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private com.bulcartech.web.entities.inventario.Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_movimiento_id", nullable = false)
    private com.bulcartech.web.entities.inventario.TipoMovimientoInventario tipoMovimiento;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "cantidad", nullable = false, precision = 14, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "saldo_cantidad", precision = 14, scale = 3)
    private BigDecimal saldoCantidad;

    @Column(name = "documento_referencia", length = 50)
    private String documentoReferencia;

    @Column(name = "origen_tabla", nullable = false, length = 50)
    private String origenTabla;

    @Column(name = "origen_id", nullable = false)
    private Long origenId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = true)
    private com.bulcartech.web.entities.User usuario;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        fecha = fecha == null ? now : fecha;
        createdAt = createdAt == null ? now : createdAt;
    }
}
