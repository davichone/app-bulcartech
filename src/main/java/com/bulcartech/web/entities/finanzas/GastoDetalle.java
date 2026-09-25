package com.bulcartech.web.entities.finanzas;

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
@Table(name = "gasto_detalle", schema = "finanzas")
public class GastoDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gasto_id", nullable = false)
    private com.bulcartech.web.entities.finanzas.Gasto gasto;

    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @Column(name = "cantidad", precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal importeTotalLinea;
}
