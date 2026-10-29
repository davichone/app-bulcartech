package com.bulcartech.web.entities.comercial;

import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.entities.terceros.Empleado;
import com.bulcartech.web.entities.terceros.Proveedor;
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
@Table(name = "compras", schema = "comercial")
public class Compra {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_destino_id", nullable = false)
    private Almacen almacenDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comprador_id", nullable = false)
    private Empleado comprador;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "tipo_documento", length = 20)
    private String tipoDocumento;

    @Column(name = "serie_documento", length = 10)
    private String serieDocumento;

    @Column(name = "numero_documento", length = 20)
    private String numeroDocumento;

    @Column(name = "forma_pago", nullable = false, length = 20)
    private String formaPago;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseSinIgv;

    @Column(name = "igv", nullable = false, precision = 12, scale = 2)
    private BigDecimal igv;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private User usuario;
    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @PrePersist
    void prePersist() {
        LocalDateTime n = LocalDateTime.now();
        fecha = fecha == null ? LocalDate.now() : fecha;
        estado = estado == null ? "pendiente" : estado;
        createdAt = createdAt == null ? n : createdAt;
        updatedAt = n;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
