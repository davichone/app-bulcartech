package com.bulcartech.web.dto.finanzas;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class MovimientoManualForm {
    private Long cuentaFinancieraId;
    private Long almacenId;
    private String tipoMovimiento;
    private String concepto;
    private BigDecimal monto;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    private String observaciones;
}
