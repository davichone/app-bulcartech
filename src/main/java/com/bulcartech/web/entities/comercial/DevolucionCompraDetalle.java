package com.bulcartech.web.entities.comercial;

import com.bulcartech.web.entities.inventario.Producto;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "devolucion_compra_detalle", schema = "comercial")
public class DevolucionCompraDetalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "devolucion_compra_id", nullable = false)
    private DevolucionCompra devolucionCompra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compra_detalle_id", nullable = false)
    private CompraDetalle compraDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "costo_unitario", nullable = false, precision = 10, scale = 4)
    private BigDecimal precioFinalUnitario;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal importeTotalLinea;
}
