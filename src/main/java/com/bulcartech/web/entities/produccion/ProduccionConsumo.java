package com.bulcartech.web.entities.produccion;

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
@Table(name = "produccion_consumo", schema = "produccion")
public class ProduccionConsumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produccion_detalle_id", nullable = false)
    private com.bulcartech.web.entities.produccion.ProduccionDetalle produccionDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "insumo_id", nullable = false)
    private com.bulcartech.web.entities.inventario.Producto insumo;

    @Column(name = "cantidad_consumida", nullable = false, precision = 14, scale = 4)
    private BigDecimal cantidadConsumida;
}

