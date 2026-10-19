package com.bulcartech.web.entities.finanzas;

import com.bulcartech.web.entities.general.Almacen;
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
@Table(name = "cuentas_financieras", schema = "finanzas")
public class CuentaFinanciera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "tipo", nullable = false, length = 10)
    private String tipo;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "almacen_id", nullable = true)
    private Almacen almacen;

    @Column(name = "banco", length = 50)
    private String banco;

    @Column(name = "numero_cuenta", length = 30)
    private String numeroCuenta;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "saldo_actual", nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoActual;

    @Column(name = "activo", nullable = false)
    private Boolean activo;
}

