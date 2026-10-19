package com.bulcartech.web.dto.comercial;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class DevolucionCompraForm {
    private Long compraId;
    private LocalDate fecha = LocalDate.now();
    private String motivo;
    private Long cuentaFinancieraId;
    private String observaciones;
    private List<DevolucionCompraItemForm> detalles = new ArrayList<>();
}
