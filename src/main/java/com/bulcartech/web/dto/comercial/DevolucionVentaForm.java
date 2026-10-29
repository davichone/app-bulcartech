package com.bulcartech.web.dto.comercial;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class DevolucionVentaForm {
    private Long ventaId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();
    private String motivo;
    private Long cuentaFinancieraId;
    private String observaciones;
    private List<DevolucionVentaItemForm> detalles = new ArrayList<>();
}
