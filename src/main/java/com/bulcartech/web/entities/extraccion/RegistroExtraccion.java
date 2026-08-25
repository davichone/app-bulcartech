package com.bulcartech.web.entities.extraccion;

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
@Table(name = "registros_extraccion", schema = "extraccion")
public class RegistroExtraccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cantera_id", nullable = false)
    private com.bulcartech.web.entities.general.Cantera cantera;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private com.bulcartech.web.entities.inventario.Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_destino_id", nullable = false)
    private com.bulcartech.web.entities.general.Almacen almacenDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operador_id", nullable = true)
    private com.bulcartech.web.entities.terceros.Empleado operador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maquina_id", nullable = true)
    private com.bulcartech.web.entities.maquinaria.Maquina maquina;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "cantidad_extraida", nullable = false, precision = 14, scale = 3)
    private BigDecimal cantidadExtraida;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private com.bulcartech.web.entities.User usuario;

    @PrePersist
    void prePersist() {
        fecha = fecha == null ? LocalDate.now() : fecha;
        createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }
}
