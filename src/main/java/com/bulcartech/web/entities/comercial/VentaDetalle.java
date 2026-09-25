package com.bulcartech.web.entities.comercial;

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
@Table(name = "venta_detalle", schema = "comercial")
public class VentaDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id", nullable = false)
    private com.bulcartech.web.entities.comercial.Venta venta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = true)
    private com.bulcartech.web.entities.inventario.Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maquinaria_id")
    private com.bulcartech.web.entities.maquinaria.Maquina maquinaria;

    @Column(name = "alquiler_detalle_id")
    private Long alquilerDetalleId;

    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @Column(name = "cantidad", precision = 12, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "precio_unitario", precision = 10, scale = 2)
    private BigDecimal precioFinalUnitario;

    @Column(name = "subtotal", precision = 12, scale = 2)
    private BigDecimal importeTotalLinea;
}
