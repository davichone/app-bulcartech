package com.bulcartech.web.entities.extraccion;

import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.general.Cantera;
import com.bulcartech.web.entities.maquinaria.Maquina;
import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.entities.terceros.Empleado;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private Cantera cantera;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_destino_id", nullable = false)
    private Almacen almacenDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operador_id", nullable = true)
    private Empleado operador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maquina_id", nullable = true)
    private Maquina maquina;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private User usuario;

    @PrePersist
    void prePersist() {
        fecha = fecha == null ? LocalDate.now() : fecha;
        createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }
}
