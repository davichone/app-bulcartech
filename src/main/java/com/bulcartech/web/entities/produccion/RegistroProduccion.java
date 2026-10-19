package com.bulcartech.web.entities.produccion;

import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.entities.terceros.Empleado;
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
@Table(name = "registros_produccion", schema = "produccion")
public class RegistroProduccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_id", nullable = false)
    private Almacen almacen;

    @Column(name = "fecha")
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id", nullable = true)
    private Empleado responsable;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "horas", nullable = false, precision = 6, scale = 2)
    private BigDecimal horas;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private User usuario;

    @PrePersist
    void prePersist() {
        LocalDateTime n = LocalDateTime.now();
        fecha = fecha == null ? LocalDate.now() : fecha;
        horas = horas == null ? BigDecimal.ZERO : horas;
        createdAt = createdAt == null ? n : createdAt;
        updatedAt = n;
    }
}
