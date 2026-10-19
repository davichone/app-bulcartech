package com.bulcartech.web.entities.produccion;

import com.bulcartech.web.entities.inventario.Producto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "produccion_consumo", schema = "produccion")
public class ProduccionConsumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produccion_detalle_id", nullable = false)
    private ProduccionDetalle produccionDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "insumo_id", nullable = false)
    private Producto insumo;

    @Column(name = "cantidad_consumida", nullable = false, precision = 14, scale = 4)
    private BigDecimal cantidadConsumida;
}

