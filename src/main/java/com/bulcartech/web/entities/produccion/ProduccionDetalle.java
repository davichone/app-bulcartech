package com.bulcartech.web.entities.produccion;

import com.bulcartech.web.entities.inventario.Producto;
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
@Table(name = "produccion_detalle", schema = "produccion")
public class ProduccionDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registro_id", nullable = false)
    private RegistroProduccion registro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "cantidad_buena", nullable = false)
    private Integer cantidadBuena;

    @Column(name = "cantidad_rechazada", nullable = false)
    private Integer cantidadRechazada;

    @Column(name = "motivo_rechazo", length = 200)
    private String motivoRechazo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        cantidadBuena = cantidadBuena == null ? 0 : cantidadBuena;
        cantidadRechazada = cantidadRechazada == null ? 0 : cantidadRechazada;
    }
}
