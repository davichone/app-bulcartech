package com.bulcartech.web.dto.finanzas;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class TransferenciaFinancieraForm {
    private Long cuentaOrigenId;
    private Long cuentaDestinoId;
    private Long almacenId;
    private BigDecimal monto;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    private String observaciones;
}
