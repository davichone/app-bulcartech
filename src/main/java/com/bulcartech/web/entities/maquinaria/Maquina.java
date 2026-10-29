package com.bulcartech.web.entities.maquinaria;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Esta clase no tiene inpacto alguno en el sistema actual,
 * ya que no abarca su respectiva area de negocio : Alquiler de maquinaria pesada.
 * <p>
 * Representa la maquinaria pesada manejada por la empresa desde volquetes hasta retroexcvadoras.
 *
 * @author David Rolando.
 * @version beta
 * @since 2026
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "maquinas", schema = "maquinaria")
public class Maquina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_maquina_id", nullable = false)
    private TipoMaquina tipoMaquina;

    @Column(name = "marca", length = 50)
    private String marca;

    @Column(name = "modelo", length = 50)
    private String modelo;

    @Column(name = "anio_fabricacion")
    private Integer anioFabricacion;

    @Column(name = "placa", length = 20)
    private String placa;

    @Column(name = "numero_serie", length = 50)
    private String numeroSerie;

    @Column(name = "horometro_actual", precision = 10, scale = 2)
    private BigDecimal horometroActual;

    @Column(name = "kilometraje_actual", precision = 10, scale = 2)
    private BigDecimal kilometrajeActual;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "fecha_adquisicion")
    private LocalDate fechaAdquisicion;

    @Column(name = "valor_adquisicion", precision = 12, scale = 2)
    private BigDecimal valorAdquisicion;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}

